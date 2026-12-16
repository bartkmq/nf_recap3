import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShopService {
    private final ProductRepo productRepo = new ProductRepo();
    private final OrderRepo orderRepo = new OrderMapRepo();

    public Order addOrder(List<String> productIds) throws ProductNotFoundException {
        List<Product> products = new ArrayList<>();
        for (String productId : productIds) {
            Product productToOrder = productRepo.getProductById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product mit der Id: " + productId + " konnte nicht bestellt werden!"));
            products.add(productToOrder);
        }

        Order newOrder = new Order(UUID.randomUUID().toString(), products, LocalDateTime.now());

        return orderRepo.addOrder(newOrder);
    }

    public OrderStatus getOrderStatus(String id) {
        return orderRepo.getOrderStatus(id);
    }

    public void updateOrder(String orderId, OrderStatus status) {
        orderRepo.updateOrderStatus(orderId, status);
    }

    public List<Order> getOrdersWithStatus(OrderStatus status) {
        return orderRepo.getOrders().stream()
                .filter(o -> o.status() == status)
                .toList();
    }
}
