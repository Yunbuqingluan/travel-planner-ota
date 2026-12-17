package edu.travel.ota.controller;
import edu.travel.ota.dto.R; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import edu.travel.ota.util.IdentityGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.util.Map;
public class ProductServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // P2：营销方产品管理列表（含下架），需 ADMIN 令牌
        if ("manage".equals(req.getParameter("action"))) {
            Map<String,Object> me = IdentityGuard.current(req);
            if (me == null || !"ADMIN".equals(String.valueOf(me.get("role")))) {
                write(resp, R.fail("FORBIDDEN", "产品管理仅营销方可查看")); return;
            }
            write(resp, R.ok(new edu.travel.ota.dao.ProductDao().manageList())); return;
        }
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
    /** P2：营销方新增/改价改库存/上下架产品 */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String,Object> me = IdentityGuard.current(req);
        if (me == null || !"ADMIN".equals(String.valueOf(me.get("role")))) {
            write(resp, R.fail("FORBIDDEN", "产品管理仅营销方可操作")); return;
        }
        String body = new String(req.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        Map<String,Object> m = edu.travel.ota.util.JsonUtil.parseObject(body);
        String action = m.get("action") == null ? "" : String.valueOf(m.get("action"));
        edu.travel.ota.dao.ProductDao dao = new edu.travel.ota.dao.ProductDao();
        boolean ok;
        if ("create".equals(action)) {
            ok = dao.create(s(m.get("title")), s(m.get("type")), s(m.get("city")), num(s(m.get("price"))),
                    integer(m.get("stock"), 0), s(m.get("coverUrl")));
        } else if ("update".equals(action)) {
            long id = longOf(m.get("id"));
            ok = dao.update(id, num(s(m.get("price"))), m.get("stock")==null?null:integer(m.get("stock"),0), s(m.get("status")));
        } else { write(resp, R.fail("INVALID_PARAM", "未知 action")); return; }
        write(resp, ok ? R.ok("产品已保存", null) : R.fail("ERROR", "操作失败（参数非法或产品不存在）"));
    }
    private String s(Object o){ return o==null?"":String.valueOf(o); }
    private int integer(Object o,int def){ try{ return Integer.parseInt(String.valueOf(o)); }catch(Exception e){ return def; } }
    private long longOf(Object o){ try{ return Long.parseLong(String.valueOf(o)); }catch(Exception e){ return 0; } }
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
