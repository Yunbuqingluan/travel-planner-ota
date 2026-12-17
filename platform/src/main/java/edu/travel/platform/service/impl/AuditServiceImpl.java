package edu.travel.platform.service.impl;
import edu.travel.platform.dao.PlanAuditDao; import edu.travel.platform.dto.Bop;
import edu.travel.platform.service.*;
import java.math.BigDecimal; import java.util.List;
public class AuditServiceImpl implements AuditService {
    private final PlanAuditDao dao = new PlanAuditDao();
    private final CampaignService campaigns = new CampaignServiceImpl();
    private Bop r(String code,String msg){ return new Bop(code,msg,null); }
    public Bop submit(long planId,String title,long supplierId,String site,
                      String destination,BigDecimal budget,long contentId,BigDecimal rate,
                      BigDecimal unitPrice,String budgetPeriod,String mediaSites,String adSlot,
                      String timeWindow,String startAt,String endAt){
        if (planId <= 0 || title == null || title.trim().isEmpty())
            return r("INVALID_PARAM","计划编号与标题必填");
        String c = dao.submit(planId,title,supplierId,site,destination,budget,contentId,rate,
                unitPrice,budgetPeriod,mediaSites,adSlot,timeWindow,startAt,endAt);
        if("SUCCESS".equals(c)) return r("SUCCESS","计划已提交，等待营销方审核");
        if("DUPLICATE".equals(c)) return r("DUPLICATE","已有相同编号的计划在审核中");
        return r("ERROR","系统错误");
    }
    public Bop review(long id,String decision,String reviewer,String reason){
        if(!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) return r("INVALID_PARAM","决策非法");
        if("REJECTED".equals(decision) && (reason==null || reason.trim().isEmpty()))
            return r("INVALID_PARAM","驳回计划必须填写原因");
        String c = dao.review(id,decision,reviewer,reason);
        if("SUCCESS".equals(c)) {
            int n = "APPROVED".equals(decision) ? campaigns.activateForPlan(id) : 0;
            return new Bop("SUCCESS", "审核完成" + (n > 0 ? "，已生成 " + n + " 条投放活动" : ""), n);
        }
        if("STATE_CONFLICT".equals(c)) return r("STATE_CONFLICT","该计划已审核，不可重复操作");
        return r("ERROR","系统错误");
    }
    public Bop withdraw(long id, Long supplierId){
        String c = dao.withdraw(id,supplierId);
        if("SUCCESS".equals(c)) return r("SUCCESS","计划已撤回，可修改后重新提交");
        if("NOT_FOUND".equals(c)) return r("FORBIDDEN","只能撤回本人提交的待审核计划");
        return r("STATE_CONFLICT","该计划不可撤回");
    }
    public Bop update(long id, Long supplierId, String title, String destination,
                      BigDecimal budget, long contentId, BigDecimal rate,
                      BigDecimal unitPrice,String budgetPeriod,String mediaSites,String adSlot,
                      String timeWindow,String startAt,String endAt){
        if(title==null || title.trim().isEmpty()) return r("INVALID_PARAM","计划标题不能为空");
        if(budget==null || budget.compareTo(BigDecimal.ZERO)<=0) return r("INVALID_PARAM","预算必须大于 0");
        String c = dao.update(id,supplierId,title,destination,budget,contentId,rate,
                unitPrice,budgetPeriod,mediaSites,adSlot,timeWindow,startAt,endAt);
        if("SUCCESS".equals(c)) return r("SUCCESS","计划已更新，等待重新审核");
        if("NOT_FOUND".equals(c)) return r("FORBIDDEN","只能修改本人提交的待审核计划");
        return r("STATE_CONFLICT","该计划不可修改");
    }
    public List<?> list(Long supplierId){ return dao.list(supplierId); }
}
