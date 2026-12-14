package edu.travel.guide.controller;
import edu.travel.guide.dto.R; import edu.travel.guide.service.*; import edu.travel.guide.service.impl.*; import edu.travel.guide.util.JsonUtil;
import jakarta.servlet.http.*; import java.io.IOException;
public class ContentServlet extends HttpServlet {
    private final SiteService service=new SiteServiceImpl();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        String idStr=req.getParameter("id");
        if(idStr!=null&&!idStr.trim().isEmpty()){
            try { Object d=service.contentDetail(Long.parseLong(idStr.trim()));
                write(resp,d!=null?R.ok(d):R.fail("NOT_FOUND","内容不存在"));
            } catch(NumberFormatException e){ write(resp,R.fail("INVALID_PARAM","id 格式错误")); }
            return;
        }
        write(resp,R.ok(service.listContent(req.getParameter("dest"))));
    }
    private void write(HttpServletResponse resp,R r) throws IOException { resp.getWriter().write(JsonUtil.toJson(r)); }
}
