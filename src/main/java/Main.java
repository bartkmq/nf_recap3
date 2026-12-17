import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Stream;

public class Main {
    OrderRepo orderRepo = new OrderListRepo();
    ProductRepo productRepo = new ProductRepo();
    ShopService shop = new ShopService(
            productRepo, orderRepo, () -> UUID.randomUUID().toString()
    );

    static void main(String[] args) {
        new Main().run();
    }

    public void run(){
        Product apfel = productRepo.addProduct(new Product("1", "Apfel"));
        Product orange = productRepo.addProduct(new Product("2", "Orange"));
        Product birne = productRepo.addProduct(new Product("3", "Birne"));
        Product banana = productRepo.addProduct(new Product("4", "Banane"));
        String[][] productIdsForOrder = {
                {"3"},
                {"3", "4"},
                {"4"},
        };
        for (String[] productIds : productIdsForOrder) {
            try {
                Order order = shop.addOrder(Arrays.asList(productIds));
                
                IO.print("Added: ");
                IO.println(order);
            } catch (ProductNotFoundException e) {
                IO.println(e.getMessage());
            }
        }
        IO.println();

        var oldestPendingOrder = shop.getOldestOrderPerStatus();
        IO.println("getOldestOrderPerStatus: " + oldestPendingOrder);
        IO.print("Oldest pending order: " + oldestPendingOrder.get(OrderStatus.PROCESSING));
        IO.println();
        IO.println();

        // Bonus: Transaction File
        record Transaction(String op, String orderId, String[] args) {
            public static Transaction fromLineElement(String[] elements) {
                var op = elements[0];
                var orderId = elements.length > 1 ? elements[1] : "";
                var args = elements.length > 2 ? Arrays.copyOfRange(elements, 2, elements.length) : new String[0];
                return new Transaction(op, orderId, args);
            }
        };

        Transaction[] transactions = new Transaction[0];
        final String fileName = "transactions.txt";
        try (Stream<String> lines = Files.lines(Paths.get(fileName))) {
            transactions = lines
                    .map(String::trim)
                    .filter(line -> !line.isBlank())
                    .map(line -> line.split(" "))
                    .map(Transaction::fromLineElement)
                    .toArray(Transaction[]::new);
        } catch (NoSuchFileException nsfe) {
            IO.println("%s not found (%s)".formatted(fileName, nsfe.getMessage()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        IO.println("transactions: " + Arrays.toString(transactions));

        for (Transaction transaction : transactions) {
            switch (transaction.op) {
                case "addOrder" -> {
                    try {
                        shop.addOrder(transaction.orderId, Arrays.asList(transaction.args));
                    } catch (ProductNotFoundException e) {
                        IO.println(e.getMessage());
                    }
                }
                case "setStatus" -> {
                    shop.updateOrder(transaction.orderId, OrderStatus.valueOf(transaction.args[0]));
                }
                case "printOrders" -> IO.println(orderRepo.getOrders());
            }
        }
    }
}
