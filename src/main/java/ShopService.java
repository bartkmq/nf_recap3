import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ShopService {
    private final ProductRepo productRepo;
    private final OrderRepo orderRepo;
    private final IdService idService;

    public Order addOrder(String orderId, List<String> productIds) throws ProductNotFoundException {
        List<Product> products = new ArrayList<>();
        for (String productId : productIds) {
            Product productToOrder = productRepo.getProductById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product mit der Id: " + productId + " konnte nicht bestellt werden!"));
            products.add(productToOrder);
        }

        Order newOrder = new Order(orderId, products, LocalDateTime.now());

        return orderRepo.addOrder(newOrder);
    }

    public Order addOrder(List<String> productIds) throws ProductNotFoundException {
        return addOrder(idService.generateId(), productIds);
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

    public Map<OrderStatus, Order> getOldestOrderPerStatus() {
        return orderRepo.getOrders().stream()
                .collect(
                        Collectors.toMap(
                                Order::status,
                                Function.identity(), // return order itself
                                BinaryOperator.maxBy( // merge collisions by keeping oldest
                                        Comparator.comparing(Order::createdAt))
                        ));
    }
}
