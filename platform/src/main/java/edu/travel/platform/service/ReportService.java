package edu.travel.platform.service;
import java.util.*;
public interface ReportService {
    List<?> byPlan(Long supplierId);
    List<?> bySite(Long supplierId);
    List<?> byDay(Long supplierId);
    List<?> byProduct(Long supplierId);
    Map<String,Object> summary(Long supplierId);
}
