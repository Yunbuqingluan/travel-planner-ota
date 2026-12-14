package edu.travel.vlog.service;
import edu.travel.vlog.dto.Bop; import edu.travel.vlog.model.Content; import java.util.List;
public interface SiteService {
    Bop register(String username,String password);
    Bop login(String username,String password);
    List<Content> listContent(String dest);
    Content contentDetail(long id);
}
