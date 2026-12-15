package edu.travel.ota.controller;
import edu.travel.ota.dto.R; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import jakarta.servlet.http.*; import java.io.IOException;
public class ProductServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String city = req.getParameter("city");
        String type = req.getParameter("type");
        java.math.BigDecimal min = num(req.getParameter("minPrice"));
        java.math.BigDecimal max = num(req.getParameter("maxPrice"));
        String sort = req.getParameter("sort");
        int page = positive(req.getParameter("page"), 1);
        int size = positive(req.getParameter("size"), 12);
        if (city==null && type==null && min==null && max==null && sort==null) {
            write(resp, R.ok(service.list(city)));
        } else {
            write(resp, R.ok(service.search(city, type, min, max, sort, page, size)));
        }
    }
    private java.math.BigDecimal num(String s) {
        try { return (s==null||s.isEmpty())?null:new java.math.BigDecimal(s); } catch (Exception e) { return null; }
    }
    private int positive(String s, int def) {
        try { int v=Integer.parseInt(s); return v>0?v:def; } catch (Exception e) { return def; }
    }
    private void write(HttpServletResponse resp, R r) throws IOException {
        resp.getWriter().write(edu.travel.ota.util.JsonUtil.toJson(r));
    }
}
