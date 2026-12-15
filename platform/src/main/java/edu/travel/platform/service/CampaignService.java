package edu.travel.platform.service;
import java.util.*;
public interface CampaignService {
    int activateForPlan(long planAuditId);
    List<?> list(Long supplierId);
    Map<String,Object> findByPromo(String promo);
    boolean toggle(long id, Long supplierId);
    Map<String,Object> attribution(String promo);
}
