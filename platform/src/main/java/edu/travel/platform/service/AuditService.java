package edu.travel.platform.service;
import edu.travel.platform.dto.Bop;
import java.math.BigDecimal;
import java.util.List;
public interface AuditService {
    Bop submit(long planId, String title, long supplierId, String site,
               String destination, BigDecimal budget, long contentId, BigDecimal rate,
               BigDecimal unitPrice, String budgetPeriod, String mediaSites, String adSlot,
               String timeWindow, String startAt, String endAt);
    Bop review(long id, String decision, String reviewer, String reason);
    Bop withdraw(long id, Long supplierId);
    Bop update(long id, Long supplierId, String title, String destination,
               BigDecimal budget, long contentId, BigDecimal rate,
               BigDecimal unitPrice, String budgetPeriod, String mediaSites, String adSlot,
               String timeWindow, String startAt, String endAt);
    List<?> list(Long supplierId);
}
