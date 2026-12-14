package edu.travel.guide.service.impl;
import edu.travel.guide.dao.*; import edu.travel.guide.dto.Bop; import edu.travel.guide.model.Content; import edu.travel.guide.service.SiteService;
import java.util.List;
public class SiteServiceImpl implements SiteService {
    private final SiteUserDao userDao=new SiteUserDao("guide");
    private final ContentDao contentDao=new ContentDao();
    public Bop register(String u,String p){ return userDao.register(u,p); }
    public Bop login(String u,String p){ return userDao.login(u,p); }
    public List<Content> listContent(String dest){ return contentDao.list(dest); }
    public Content contentDetail(long id){ return contentDao.detail(id); }
}
