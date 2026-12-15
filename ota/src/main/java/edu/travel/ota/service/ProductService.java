package edu.travel.ota.service;
import edu.travel.ota.dto.BookingResult;
import edu.travel.ota.model.*;
import java.util.List;
public interface ProductService {
    List<Product> list(String city);
    List<Product> search(String city,String type,java.math.BigDecimal min,java.math.BigDecimal max,String sort,int page,int size);
    BookingResult book(String openid, long productId, int qty, String promoCode);
    default BookingResult book(String openid, long productId, int qty) { return book(openid, productId, qty, ""); }
    List<Order> orders(String openid);
    boolean cancelOrder(long orderId, String openid);
    BookingResult book(String openid,long productId,int qty,String promoCode,String departDate,String specs);
}
