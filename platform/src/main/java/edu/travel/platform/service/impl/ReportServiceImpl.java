package edu.travel.platform.service.impl;
import edu.travel.platform.dao.ReportDao;
import edu.travel.platform.service.ReportService;
import java.util.*;
public class ReportServiceImpl implements ReportService {
    private final ReportDao dao = new ReportDao();
    @Override public List<?> byPlan(Long sid) { return dao.byPlan(sid); }
    @Override public List<?> bySite(Long sid) { return dao.bySite(sid); }
    @Override public List<?> byDay(Long sid) { return dao.byDay(sid); }
    @Override public List<?> byProduct(Long sid) { return dao.byProduct(sid); }
    @Override public Map<String,Object> summary(Long sid) { return dao.summary(sid); }
}
