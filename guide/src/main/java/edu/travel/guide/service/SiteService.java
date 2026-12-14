package edu.travel.guide.service;
import edu.travel.guide.dto.Bop; import edu.travel.guide.model.Content; import java.util.List;
public interface SiteService {
    Bop register(String username,String password);
    Bop login(String username,String password);
    List<Content> listContent(String dest);
    Content contentDetail(long id);
}
