import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShopServiceTest {
    ShopService shopService;

    @BeforeEach
    void setUp() {
        shopService = new ShopService();
    }

    @AfterEach
    void tearDown() {
        shopService = null;
    }

    @Test
    void addOrderTest() {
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
    void addOrderTest_whenInvalidProductId_expectNull() {
        //GIVEN
        List<String> productsIds = List.of("1", "2");

        //WHEN
        Order actual = shopService.addOrder(productsIds);

        //THEN
        assertNull(actual);
    }

    @Test
    void getOrderStatus() {
        //GIVEN
        List<String> productsIds = List.of("1");
        Order order = shopService.addOrder(productsIds);

        //WHEN
        OrderStatus actual = shopService.getOrderStatus(order.id());

        //THEN
        OrderStatus expected = OrderStatus.PROCESSING;
        assertEquals(expected, shopService.getOrderStatus(order.id()));
    }

    @Test
    void updateOrderStatus() {
        //GIVEN
        List<String> productsIds = List.of("1");
        Order order = shopService.addOrder(productsIds);
        shopService.updateOrderStatus(order.id(), OrderStatus.COMPLETED);

        //WHEN
        OrderStatus actual = shopService.getOrderStatus(order.id());

        //THEN
        OrderStatus expected = OrderStatus.COMPLETED;
        assertEquals(expected, shopService.getOrderStatus(order.id()));
    }
}
