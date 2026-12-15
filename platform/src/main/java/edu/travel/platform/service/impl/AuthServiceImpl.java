package edu.travel.platform.service.impl;
import edu.travel.platform.dao.AccountDao; import edu.travel.platform.dto.Bop;
import edu.travel.platform.service.AuthService; import java.util.List;
public class AuthServiceImpl implements AuthService {
    private final AccountDao dao=new AccountDao();
    public Bop register(String u,String p,String r){ return dao.register(u,p,r); }
    public Bop login(String u,String p){ return dao.login(u,p); }
    public Bop verify(String token){ return dao.verify(token); }
    public Bop logout(String token){ return dao.logout(token); }
    public List<?> listMembers(){ return dao.listMembers(); }
}
