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
        int n = dao.activate(planAuditId, promo, contentId, site, "首页推荐位");
        String media = "guide".equals(site) ? "vlog" : "guide";
        n += dao.activate(planAuditId, promo + "-" + media.toUpperCase(), contentId, media, "内容页推荐位");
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
