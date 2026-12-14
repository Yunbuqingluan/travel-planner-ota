package edu.travel.ota.service.impl;
import edu.travel.ota.dao.*; import edu.travel.ota.dto.BookingResult;
import edu.travel.ota.model.*; import edu.travel.ota.service.*;
import java.sql.*; import java.util.*;
public class ProductServiceImpl implements ProductService {
    private final ProductDao productDao = new ProductDao();
    private final OrderDao orderDao = new OrderDao();
    private final CrossSiteService crossSite = new CrossSiteServiceImpl();
    public List<Product> list(String city) { return productDao.list(city); }
    public List<Order> orders(String openid) { return orderDao.listByOpenid(openid); }

    public BookingResult book(String openid, long productId, int qty) {
        if (openid == null || openid.trim().isEmpty()) return new BookingResult("NOT_LOGIN","请先设置 openid", null);
        if (qty <= 0) return new BookingResult("INVALID_PARAM","数量必须大于0", null);
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);
            // 并发核心：原子条件扣减，防止超卖
            int n = productDao.deduct(c, productId, qty);
            if (n == 0) { c.rollback(); return new BookingResult("COURSE_FULL","库存不足或已下架", null); }
            Product p = productDao.detail(productId);
            Order o = new Order();
            o.setOpenid(openid); o.setProductId(productId);
            o.setProductTitle(p != null ? p.getTitle() : ""); 
            o.setAmount(p != null ? p.getPrice().multiply(java.math.BigDecimal.valueOf(qty)) : java.math.BigDecimal.ZERO);
            long id = orderDao.insert(c, o);
            o.setId(id);
            c.commit();
            // 本地事务已提交，跨站协同失败不影响预订结果
            try {
                crossSite.reportBuy(openid, p);
                crossSite.settleCommission(openid, o, p);
            } catch (Exception ignored) {}
            return new BookingResult("SUCCESS","预订成功", o);
        } catch (SQLException e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
            String msg = e.getMessage() == null ? "" : e.getMessage();
            // 唯一索引冲突 = 重复预订，库存已在回滚中恢复
            if (msg.contains("Duplicate") || msg.contains("uk_openid_product"))
                return new BookingResult("DUPLICATE","您已预订过该产品", null);
            return new BookingResult("ERROR","系统错误: "+msg, null);
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {}
        }
    }
}
