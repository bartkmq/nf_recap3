import java.util.ArrayList;
import java.util.List;

public class OrderListRepo implements OrderRepo{
    private final List<Order> orders = new ArrayList<>();

    @Override
    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    @Override
    public Order getOrderById(String id) {
        for (Order order : orders) {
            if (order.id().equals(id)) {
                return order;
            }
        }
        return null;
    }

    @Override
    public Order addOrder(Order newOrder) {
        orders.add(newOrder);
        return newOrder;
    }

    @Override
    public void removeOrder(String id) {
        orders.removeIf(order -> order.id().equals(id));
    }

    @Override
    public void updateOrderStatus(String id, OrderStatus status) {
        var iter = orders.listIterator();
        while (iter.hasNext()) {
            Order order = iter.next();
            if (order.id().equals(id)) {
                iter.set(new Order(order.id(), order.products(), status));
            }
        }
    }
}
