package edu.travel.ota.controller;
import edu.travel.ota.dto.R; import edu.travel.ota.service.*; import edu.travel.ota.service.impl.*;
import edu.travel.ota.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException;
public class OrderServlet extends HttpServlet {
    private final ProductService service = new ProductServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String openid = req.getParameter("openid");
        resp.getWriter().write(JsonUtil.toJson(R.ok(service.orders(openid))));
    }
}
