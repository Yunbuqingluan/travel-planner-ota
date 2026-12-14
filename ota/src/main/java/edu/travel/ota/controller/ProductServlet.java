package edu.travel.ota.controller;
import edu.travel.ota.dto.R; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import jakarta.servlet.http.*; import java.io.IOException;
public class ProductServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String city = req.getParameter("city");
        write(resp, R.ok(service.list(city)));
    }
    private void write(HttpServletResponse resp, R r) throws IOException {
        resp.getWriter().write(edu.travel.ota.util.JsonUtil.toJson(r));
    }
}
