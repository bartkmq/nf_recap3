import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProductRepoTest {
    ProductRepo repo;

    @BeforeEach
    void setUp() {
        //GIVEN
        repo = new ProductRepo();
        repo.addProduct(new Product("1", "Apfel"));
    }

    @AfterEach
    void tearDown() {
        repo = null;
    }

    @Test
    void getProducts() {
        //WHEN
        List<Product> actual = repo.getProducts();

        //THEN
        List<Product> expected = new ArrayList<>();
        expected.add(new Product("1", "Apfel"));
        assertEquals(expected, actual);
    }

    @Test
    void getProductById() {
        //WHEN
        Optional<Product> actual = repo.getProductById("1");

        //THEN
        Product expected = new Product("1", "Apfel");
        assertEquals(expected, actual.orElseThrow());
    }

    @Test
    void getProductById_EmptyOptionalOnNonExistentProduct() {
        //WHEN
        Optional<Product> actual = repo.getProductById("???");

        //THEN
        Optional<Product> expected = Optional.empty();
        assertEquals(expected, actual);
    }

    @Test
    void addProduct() {
        //GIVEN
        Product newProduct = new Product("2", "Banane");

        //WHEN
        Product actual = repo.addProduct(newProduct);

        //THEN
        Product expected = new Product("2", "Banane");
        assertEquals(expected, actual);
        assertEquals(expected, repo.getProductById("2").orElseThrow());
    }

    @Test
    void removeProduct() {
        //WHEN
        repo.removeProduct("1");

        //THEN
        assertEquals(Optional.empty(), repo.getProductById("1"));
    }
}
