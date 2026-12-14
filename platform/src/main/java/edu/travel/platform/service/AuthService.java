package edu.travel.platform.service;
import edu.travel.platform.dto.Bop; import java.util.List;
public interface AuthService {
    Bop register(String username,String password,String role);
    Bop login(String username,String password);
    List<?> listMembers();
}
