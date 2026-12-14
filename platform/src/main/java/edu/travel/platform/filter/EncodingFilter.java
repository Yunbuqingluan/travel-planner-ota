package edu.travel.platform.filter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
public class EncodingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest hreq = (HttpServletRequest) req;
        HttpServletResponse hresp = (HttpServletResponse) resp;
        // 禁缓存：保证前端改动后预览立即刷新
        hresp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        hresp.setHeader("Pragma", "no-cache");
        hresp.setDateHeader("Expires", 0);
        // 请求体 UTF-8
        req.setCharacterEncoding("UTF-8");
        // 只对 API 声明响应编码；静态资源不设编码，走字节流输出（HTML 自带 BOM+meta）
        if (hreq.getRequestURI().contains("/api/")) {
            hresp.setContentType("application/json;charset=UTF-8");
        }
        chain.doFilter(req, resp);
    }
}
