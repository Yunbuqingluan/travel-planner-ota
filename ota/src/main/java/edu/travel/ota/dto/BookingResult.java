package edu.travel.ota.dto;
import edu.travel.ota.model.Order;
public class BookingResult {
    private String code; private String message; private Order order;
    public BookingResult() {}
    public BookingResult(String code, String message, Order order){ this.code=code; this.message=message; this.order=order; }
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public Order getOrder(){return order;} public void setOrder(Order v){order=v;}
}
