package edu.travel.platform.service;
import edu.travel.platform.dto.Bop; import java.util.List;
public interface AuditService {
    Bop submit(long planId,String title,long supplierId);
    Bop review(long id,String decision,String reviewer);
    List<?> list();
}
