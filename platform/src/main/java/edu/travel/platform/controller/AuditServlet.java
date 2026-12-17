package edu.travel.platform.controller;
import edu.travel.platform.dto.*; import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.RoleGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.math.BigDecimal; import java.nio.charset.StandardCharsets; import java.util.Map;
/** 分销计划：游客只读公开内容，资源方提交/查看/修改自己的计划，营销方审核全部 */
public class AuditServlet extends HttpServlet {
    private final AuditService service=new AuditServiceImpl();
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
    private R toR(Bop b){ return "SUCCESS".equals(b.getCode())?R.ok(b.getMessage(),b.getData()):R.fail(b.getCode(),b.getMessage()); }
    private String s(Object o){ return o==null?"":String.valueOf(o); }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        if(!RoleGuard.inBackstage(req)){ RoleGuard.deny(resp,"分销计划仅资源方与营销方可查看"); return; }
        Long sid = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
        if (sid == null) sid = -1L;
        write(resp,R.ok(service.list(sid)));
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String action=req.getParameter("action");
        if(!RoleGuard.inBackstage(req)){ RoleGuard.deny(resp,"请先登录资源方或营销方账号"); return; }
        String username = s(RoleGuard.current(req).get("username"));
        String body=new String(req.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        Map<String,Object> m=JsonUtil.parseObject(body); Bop b;
        if("submit".equals(action)){
            long supplierId;
            if (RoleGuard.isSupplier(req)) {
                Long mid = RoleGuard.memberId(req);
                if (mid == null) { RoleGuard.deny(resp,"资源方账号未绑定分销身份，请联系营销方"); return; }
                supplierId = mid;
            } else {
                supplierId = m.get("supplierId")==null ? 1 : Long.parseLong(s(m.get("supplierId")));
            }
            String title=s(m.get("title"));
            long planId=m.get("planId")==null?0:Long.parseLong(s(m.get("planId")));
            String site=s(m.get("site")); if(site.isEmpty()) site="ota";
            String destination=s(m.get("destination"));
            String budget=s(m.get("budget")); if(budget.isEmpty()) budget="0";
            long contentId=m.get("contentId")==null?0:Long.parseLong(s(m.get("contentId")));
            long materialId=m.get("materialId")==null?0:Long.parseLong(s(m.get("materialId")));
            if(materialId>0){
                Long exists=new edu.travel.platform.dao.MaterialDao().findId(materialId, supplierId);
                if(exists==null){ RoleGuard.deny(resp,"所选素材不存在或不属于当前资源方"); return; }
                contentId=materialId;
            }
            if(contentId<=0) contentId=1;
            BigDecimal bd; try { bd=new BigDecimal(budget); } catch(Exception e){ bd=BigDecimal.ZERO; }
            if(bd.compareTo(BigDecimal.ZERO)<=0){ RoleGuard.deny(resp,"预算必须大于 0"); return; }
            BigDecimal rate; try { rate=new BigDecimal(s(m.get("commissionRate"))); } catch(Exception e){ rate=new BigDecimal("10.00"); }
            if(rate.compareTo(BigDecimal.ZERO)<=0 || rate.compareTo(new BigDecimal("100"))>0){ RoleGuard.deny(resp,"佣金比例需在 0-100 之间"); return; }
            Config cfg = parseConfig(m,resp); if(cfg==null) return;
            b=service.submit(planId,title,supplierId,site,destination,bd,contentId,rate,
                    cfg.unitPrice,cfg.budgetPeriod,cfg.mediaSites,cfg.adSlot,cfg.timeWindow,cfg.startAt,cfg.endAt);
        } else if("review".equals(action)){
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"审核计划仅营销方可操作"); return; }
            long id=m.get("id")==null?0:Long.parseLong(s(m.get("id")));
            b=service.review(id,s(m.get("decision")),username.isEmpty()?"admin":username,s(m.get("reason")));
        } else if("reviewBatch".equals(action)){
            // P2：批量审核——逐条执行同一决定，统计成功数；拒绝时要求统一原因
            if(!RoleGuard.isAdmin(req)){ RoleGuard.deny(resp,"批量审核仅营销方可执行"); return; }
            String dec=s(m.get("decision")), reason=s(m.get("reason"));
            if("REJECTED".equalsIgnoreCase(dec) && reason.trim().isEmpty()){
                RoleGuard.deny(resp,"批量拒绝必须填写原因"); return;
            }
            Object rawIds=m.get("ids");
            String idStr = rawIds instanceof java.util.List ? String.join(",", ((java.util.List<?>)rawIds).stream().map(String::valueOf).toList()) : s(rawIds);
            int ok=0,fail=0;
            for(String part : idStr.split(",")){
                long bid; try{ bid=Long.parseLong(part.trim()); }catch(Exception e){ continue; }
                Bop rb=service.review(bid,dec,username.isEmpty()?"admin":username,reason);
                if("SUCCESS".equals(rb.getCode())) ok++; else fail++;
            }
            Map<String,Object> data=new java.util.LinkedHashMap<>(); data.put("ok",ok); data.put("fail",fail);
            write(resp,toR(new Bop("SUCCESS","批量审核完成：成功 "+ok+" 条，失败 "+fail+" 条",data))); return;
        } else if("withdraw".equals(action)){
            Long owner = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
            long id=m.get("id")==null?0:Long.parseLong(s(m.get("id")));
            b=service.withdraw(id,owner);
        } else if("update".equals(action)){
            Long owner = RoleGuard.isAdmin(req) ? null : RoleGuard.memberId(req);
            long id=m.get("id")==null?0:Long.parseLong(s(m.get("id")));
            BigDecimal bd; try { bd=new BigDecimal(s(m.get("budget"))); } catch(Exception e){ bd=BigDecimal.ZERO; }
            long contentId=m.get("materialId")==null?0:Long.parseLong(s(m.get("materialId")));
            if(contentId>0 && owner!=null){
                Long exists=new edu.travel.platform.dao.MaterialDao().findId(contentId, owner);
                if(exists==null){ RoleGuard.deny(resp,"所选素材不存在或不属于当前资源方"); return; }
            }
            BigDecimal rate; try { rate=new BigDecimal(s(m.get("commissionRate"))); } catch(Exception e){ rate=new BigDecimal("10.00"); }
            if(rate.compareTo(BigDecimal.ZERO)<=0 || rate.compareTo(new BigDecimal("100"))>0){ RoleGuard.deny(resp,"佣金比例需在 0-100 之间"); return; }
            Config cfg = parseConfig(m,resp); if(cfg==null) return;
            b=service.update(id,owner,s(m.get("title")),s(m.get("destination")),bd,contentId>0?contentId:1,rate,
                    cfg.unitPrice,cfg.budgetPeriod,cfg.mediaSites,cfg.adSlot,cfg.timeWindow,cfg.startAt,cfg.endAt);
        } else b=new Bop("INVALID_PARAM","未知 action",null);
        write(resp,toR(b));
    }

    /** 解析投放配置；校验站点列表与周期，返回 null 表示已输出错误响应 */
    private Config parseConfig(Map<String,Object> m, HttpServletResponse resp) throws IOException {
        Config c = new Config();
        try { c.unitPrice=new BigDecimal(s(m.get("unitPrice"))); } catch(Exception e){ c.unitPrice=new BigDecimal("0.05"); }
        if(c.unitPrice.compareTo(BigDecimal.ZERO)<0){ RoleGuard.deny(resp,"单价不能为负"); return null; }
        c.budgetPeriod=s(m.get("budgetPeriod")); if(c.budgetPeriod.isEmpty()) c.budgetPeriod="TOTAL";
        if(!"TOTAL".equals(c.budgetPeriod) && !"DAILY".equals(c.budgetPeriod)){
            RoleGuard.deny(resp,"预算周期只能是 TOTAL 或 DAILY"); return null;
        }
        c.mediaSites=s(m.get("mediaSites")); if(c.mediaSites.isEmpty()) c.mediaSites="OTA,GUIDE,VLOG";
        StringBuilder valid=new StringBuilder();
        for(String part : c.mediaSites.split(",")){
            String p=part.trim().toUpperCase();
            if(p.equals("OTA")||p.equals("GUIDE")||p.equals("VLOG")){ if(valid.length()>0)valid.append(','); valid.append(p); }
        }
        if(valid.length()==0){ RoleGuard.deny(resp,"投放站点至少选择 OTA/GUIDE/VLOG 之一"); return null; }
        c.mediaSites=valid.toString();
        c.adSlot=s(m.get("adSlot")); if(c.adSlot.isEmpty()) c.adSlot="首页推荐位";
        c.timeWindow=s(m.get("timeWindow")); if(c.timeWindow.isEmpty()) c.timeWindow="ALL";
        c.startAt=s(m.get("startAt")); c.endAt=s(m.get("endAt"));
        return c;
    }
    private static class Config {
        BigDecimal unitPrice; String budgetPeriod,mediaSites,adSlot,timeWindow,startAt,endAt;
    }
}
