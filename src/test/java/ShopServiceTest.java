import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ShopServiceTest {
    OrderRepo orderRepo = new OrderListRepo();
    ProductRepo productRepo = new ProductRepo();
    ShopService shopService;

    @BeforeEach
    void setUp() {
        orderRepo = new OrderListRepo();
        productRepo = new ProductRepo();
        shopService = new ShopService(
                productRepo, orderRepo, () -> UUID.randomUUID().toString()
        );
        productRepo.addProduct(new Product("1", "Apfel"));
    }

    @AfterEach
    void tearDown() {
        orderRepo = null;
        productRepo = null;
        shopService = null;
    }

    @Test
    void addOrder() throws ProductNotFoundException {
        //GIVEN
        List<String> productsIds = List.of("1");

        //WHEN
        Order actual = shopService.addOrder(productsIds);

        //THEN
        Order expected = new Order("-1", List.of(new Product("1", "Apfel")));
        assertEquals(expected.products(), actual.products());
        assertNotNull(actual.id());
    }

    @Test
    void addOrderTest_whenInvalidProductId_throw() {
        //GIVEN
        List<String> productsIds = List.of("1", "2");

        //WHEN THEN
        assertThrows(ProductNotFoundException.class, () -> shopService.addOrder(productsIds));
    }

    @Test
    void addOrderTest_createdAt_closeEnough() throws ProductNotFoundException {
        //GIVEN
        List<String> productsIds = List.of("1");

        //WHEN
        LocalDateTime actual = shopService.addOrder(productsIds).createdAt();

        //THEN
        LocalDateTime expected = LocalDateTime.now();
        assertTrue(ChronoUnit.SECONDS.between(expected, actual) < 10);
    }

    @Test
    void getOrderStatus() throws ProductNotFoundException {
        //GIVEN
        List<String> productsIds = List.of("1");
        Order order = shopService.addOrder(productsIds);

        //WHEN
        OrderStatus actual = shopService.getOrderStatus(order.id());

        //THEN
        OrderStatus expected = OrderStatus.PROCESSING;
        assertEquals(expected, actual);
    }

    @Test
    void updateOrderStatus() throws ProductNotFoundException {
        //GIVEN
        List<String> productsIds = List.of("1");
        Order order = shopService.addOrder(productsIds);
        shopService.updateOrder(order.id(), OrderStatus.COMPLETED);

        //WHEN
        OrderStatus actual = shopService.getOrderStatus(order.id());

        //THEN
        OrderStatus expected = OrderStatus.COMPLETED;
        assertEquals(expected, actual);
    }

    @Test
    void getOrdersWithStatus() throws ProductNotFoundException {
        //GIVEN
        List<String> productsIds = List.of("1");
        Order order = shopService.addOrder(productsIds);
        shopService.updateOrder(order.id(), OrderStatus.COMPLETED);

        //WHEN
        List<Order> actual = shopService.getOrdersWithStatus(OrderStatus.COMPLETED);

        //THEN
        List<Order> expected = List.of(order.withStatus(OrderStatus.COMPLETED));
        assertEquals(expected, actual);
    }
}
