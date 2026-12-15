package edu.travel.platform.service;
import edu.travel.platform.dto.Bop;
import java.math.BigDecimal;
import java.util.List;
public interface AuditService {
    Bop submit(long planId, String title, long supplierId, String site,
               String destination, BigDecimal budget, long contentId);
    Bop review(long id, String decision, String reviewer);
    List<?> list(Long supplierId);
}
