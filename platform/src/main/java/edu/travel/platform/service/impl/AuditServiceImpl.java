package edu.travel.platform.service.impl;
import edu.travel.platform.dao.PlanAuditDao; import edu.travel.platform.dto.Bop;
import edu.travel.platform.service.AuditService; import java.util.List;
public class AuditServiceImpl implements AuditService {
    private final PlanAuditDao dao=new PlanAuditDao();
    private Bop r(String code,String msg){ return new Bop(code,msg,null); }
    public Bop submit(long planId,String title,long supplierId){
        String c=dao.submit(planId,title,supplierId);
        if("SUCCESS".equals(c)) return r("SUCCESS","提交成功");
        if("DUPLICATE".equals(c)) return r("DUPLICATE","已提交过该计划");
        return r("ERROR","系统错误");
    }
    public Bop review(long id,String decision,String reviewer){
        if(!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) return r("INVALID_PARAM","决策非法");
        String c=dao.review(id,decision,reviewer);
        if("SUCCESS".equals(c)) return r("SUCCESS","审核完成");
        if("STATE_CONFLICT".equals(c)) return r("STATE_CONFLICT","该计划已审核，不可重复操作");
        return r("ERROR","系统错误");
    }
    public List<?> list(){ return dao.list(); }
}
