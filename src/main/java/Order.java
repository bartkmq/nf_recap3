import lombok.With;

import java.time.LocalDateTime;
import java.util.List;

@With
public record Order(
        String id,
        List<Product> products,
        OrderStatus status,
        LocalDateTime createdAt
) {
    public Order(String id, List<Product> products, LocalDateTime createdAt) {
        this(id, products, OrderStatus.PROCESSING, createdAt);
    }

    public Order(String id, List<Product> products) {
        this(id, products, OrderStatus.PROCESSING, LocalDateTime.now());
    }
}
