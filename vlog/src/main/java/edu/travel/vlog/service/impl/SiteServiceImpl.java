package edu.travel.vlog.service.impl;
import edu.travel.vlog.dao.*; import edu.travel.vlog.dto.Bop; import edu.travel.vlog.model.Content; import edu.travel.vlog.service.SiteService;
import java.util.List;
public class SiteServiceImpl implements SiteService {
    private final SiteUserDao userDao=new SiteUserDao("vlog");
    private final ContentDao contentDao=new ContentDao();
    public Bop register(String u,String p){ return userDao.register(u,p); }
    public Bop login(String u,String p){ return userDao.login(u,p); }
    public List<Content> listContent(String dest){ return contentDao.list(dest); }
    public Content contentDetail(long id){ return contentDao.detail(id); }
}
