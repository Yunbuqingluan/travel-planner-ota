package edu.travel.platform.controller;
import edu.travel.platform.service.*; import edu.travel.platform.service.impl.*;
import edu.travel.platform.util.JsonUtil; import edu.travel.platform.util.AdminGuard;
import jakarta.servlet.http.*; import java.io.IOException; import java.nio.charset.StandardCharsets; import java.util.*;
public class ProfileServlet extends HttpServlet {
    private final DataService service = new DataServiceImpl();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String openid = req.getParameter("openid");
        if (openid == null) openid = "";
        String action = req.getParameter("action");
        Object data;
        if ("recommend".equals(action)) data = service.recommend(openid);
        else {
            if(!AdminGuard.isAdmin(req)){ AdminGuard.deny(resp); return; }
            data = service.profile(openid);
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", data, openid.isEmpty() ? "未指定 openid" : "ok"));
    }
    /** 轻量包装成 R 结构，避免依赖改动 */
}
