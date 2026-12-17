package edu.travel.platform.service.impl;
import edu.travel.platform.dao.*;
import edu.travel.platform.service.CampaignService;
import java.util.*;
/** 审核通过 → 生成推广码 → 自动铺投放活动，整个过程幂等 */
public class CampaignServiceImpl implements CampaignService {
    private final CampaignDao dao = new CampaignDao();
    private final PlanAuditDao planDao = new PlanAuditDao();

    @Override
    public int activateForPlan(long planAuditId) {
        Map<String,Object> p = planDao.detail(planAuditId);
        if (p == null || !"APPROVED".equals(String.valueOf(p.get("status")))) return 0;
        String promo = p.get("promoCode") == null ? "" : String.valueOf(p.get("promoCode"));
        if (promo.trim().isEmpty()) {
            promo = "PROMO-" + p.get("planId") + "-" +
                    UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
            planDao.setPromo(planAuditId, promo);
        }
        long contentId = p.get("contentId") == null ? 0 : Long.parseLong(String.valueOf(p.get("contentId")));
        String site = p.get("site") == null ? "ota" : String.valueOf(p.get("site"));
        Object up = p.get("unitPrice");
        java.math.BigDecimal unitPrice;
        try { unitPrice = up==null ? new java.math.BigDecimal("0.05") : new java.math.BigDecimal(String.valueOf(up)); }
        catch (Exception e) { unitPrice = new java.math.BigDecimal("0.05"); }
        String timeWindow = p.get("timeWindow")==null ? "ALL" : String.valueOf(p.get("timeWindow"));
        String startAt = p.get("startAt")==null ? "" : String.valueOf(p.get("startAt"));
        String endAt = p.get("endAt")==null ? "" : String.valueOf(p.get("endAt"));
        String slot = p.get("adSlot")==null||String.valueOf(p.get("adSlot")).isEmpty() ? "首页推荐位" : String.valueOf(p.get("adSlot"));
        // 资源方自配投放站点：默认站点必建一条（OTA），其余按 mediaSites 逗号列表生成
        String mediaSites = p.get("mediaSites")==null||String.valueOf(p.get("mediaSites")).isEmpty()
                ? "OTA,GUIDE,VLOG" : String.valueOf(p.get("mediaSites"));
        int n = 0;
        java.util.Set<String> done = new java.util.HashSet<>();
        String[] sites = mediaSites.split(",");
        for (String raw : sites) {
            String s = raw.trim().toLowerCase();
            if (s.isEmpty() || !done.add(s)) continue;
            String code = s.equals("ota") ? promo : promo + "-" + s.toUpperCase();
            n += dao.activate(planAuditId, code, contentId, s, slot, timeWindow, startAt, endAt, unitPrice);
        }
        // 兜底：若配置里没有站点主站，至少保证主站有一条活动
        if (n == 0) n = dao.activate(planAuditId, promo, contentId, site, slot, timeWindow, startAt, endAt, unitPrice);
        return n;
    }
    @Override public List<?> list(Long supplierId) { return dao.list(supplierId); }
    @Override public Map<String,Object> findByPromo(String promo) { return dao.findByPromo(promo); }
    @Override public boolean toggle(long id, Long supplierId) {
        Map<String,Object> cur = null;
        for (Object o : dao.list(supplierId)) {
            Map<?,?> m = (Map<?,?>) o;
            if (((Number) m.get("id")).longValue() == id) { cur = (Map<String,Object>) o; break; }
        }
        if (cur == null) return false;
        String next = "ON".equals(String.valueOf(cur.get("status"))) ? "OFF" : "ON";
        return dao.toggle(id, next, supplierId);
    }
    @Override public Map<String,Object> attribution(String promo) { return dao.attribution(promo); }
}
