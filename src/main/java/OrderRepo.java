import java.util.List;

public interface OrderRepo {

    List<Order> getOrders();

    Order getOrderById(String id);

    Order addOrder(Order newOrder);

    void removeOrder(String id);

    default OrderStatus getOrderStatus(String id) {
        Order order = getOrderById(id);
        return order != null ? order.status() : null;
    }

    void updateOrderStatus(String id, OrderStatus status);
}
