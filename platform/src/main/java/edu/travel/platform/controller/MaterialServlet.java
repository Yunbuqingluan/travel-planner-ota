package edu.travel.platform.controller;
import edu.travel.platform.dao.MaterialDao;
import edu.travel.platform.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException;
/** 投放素材：公开可读，资源方与站点选素材用 */
public class MaterialServlet extends HttpServlet {
    private final MaterialDao dao = new MaterialDao();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(JsonUtil.toJson("SUCCESS", dao.list(req.getParameter("site")), "ok"));
    }
}
