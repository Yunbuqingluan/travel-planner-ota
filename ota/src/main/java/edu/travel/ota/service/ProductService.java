package edu.travel.ota.service;
import edu.travel.ota.dto.BookingResult;
import edu.travel.ota.model.*;
import java.util.List;
public interface ProductService {
    List<Product> list(String city);
    BookingResult book(String openid, long productId, int qty);
    List<Order> orders(String openid);
}
