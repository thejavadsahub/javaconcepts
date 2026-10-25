package database;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * SQL vs NoSQL: the same 3 orders stored in two data models.
 *
 * This is a plain-Java model of what a real SQLite run showed.
 *  - SQL (normalized): customers, products, orders and order_items are separate tables, so reading
 *    one order is a JOIN over 4 tables. Renaming a product touches 1 row and every order sees it.
 *  - Document model (NoSQL): each order is ONE document with the customer and item names copied in.
 *    Reading one order is a single document lookup, but renaming a product must update every
 *    document that contains it.
 */
public class SqlVsNoSqlDemo {

    record Customer(int id, String name) { }

    static class Product {
        final String id;
        String name;

        Product(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    record Order(int id, int customerId) { }

    record OrderItem(int orderId, String productId) { }

    /** One order as a document: names are copied in, there is nothing to join. */
    static class OrderDocument {
        final int id;
        final String customer;
        final List<String> items;

        OrderDocument(int id, String customer, List<String> items) {
            this.id = id;
            this.customer = customer;
            this.items = items;
        }

        String toJson() {
            StringBuilder itemList = new StringBuilder();
            for (String item : items) {
                if (itemList.length() > 0) itemList.append(", ");
                itemList.append('"').append(item).append('"');
            }
            return "{\"_id\": " + id + ", \"customer\": \"" + customer + "\", \"items\": [" + itemList + "]}";
        }
    }

    static final List<Customer> customers = List.of(new Customer(1, "Ana"));
    static final List<Product> products = List.of(
            new Product("K", "Keyboard"), new Product("M", "Mouse"), new Product("N", "Monitor"));
    static final List<Order> orders = List.of(new Order(7, 1), new Order(8, 1), new Order(9, 1));
    static final List<OrderItem> orderItems = List.of(
            new OrderItem(7, "K"), new OrderItem(7, "M"), new OrderItem(8, "M"),
            new OrderItem(8, "N"), new OrderItem(9, "M"));

    /** SELECT o.id, c.name, p.name FROM orders o JOIN customers c JOIN order_items i JOIN products p WHERE o.id = ? */
    static List<String> readOrderWithJoin(int orderId, int[] rowsTouched) {
        List<String> rows = new ArrayList<>();
        for (Order order : orders) {
            if (order.id() != orderId) continue;
            rowsTouched[0]++;                                              // 1 row from orders
            Customer customer = customers.stream().filter(c -> c.id() == order.customerId()).findFirst().get();
            rowsTouched[1]++;                                              // 1 row from customers
            for (OrderItem item : orderItems) {
                if (item.orderId() != orderId) continue;
                rowsTouched[2]++;                                          // rows from order_items
                Product product = products.stream().filter(p -> p.id.equals(item.productId())).findFirst().get();
                rowsTouched[3]++;                                          // rows from products
                rows.add("(" + orderId + ", " + customer.name() + ", " + product.name + ")");
            }
        }
        return rows;
    }

    public static void main(String[] args) {
        int[] touched = new int[4];
        List<String> rows = readOrderWithJoin(7, touched);
        System.out.println("SQL read order 7: " + rows
                + " | tables joined: [orders, customers, order_items, products] 4");
        System.out.println("  rows touched: orders " + touched[0] + " + customers " + touched[1]
                + " + order_items " + touched[2] + " + products " + touched[3]
                + " = " + (touched[0] + touched[1] + touched[2] + touched[3]));

        int rowsUpdated = 0;                                               // UPDATE products SET name = 'Mouse v2' WHERE id = 'M'
        for (Product product : products) {
            if (product.id.equals("M")) {
                product.name = "Mouse v2";
                rowsUpdated++;
            }
        }
        System.out.println("SQL rename Mouse: rows updated = " + rowsUpdated);
        System.out.println("  order 8 now: " + readOrderWithJoin(8, new int[4]));

        List<OrderDocument> documents = List.of(
                new OrderDocument(7, "Ana", new ArrayList<>(List.of("Keyboard", "Mouse"))),
                new OrderDocument(8, "Ana", new ArrayList<>(List.of("Mouse", "Monitor"))),
                new OrderDocument(9, "Ana", new ArrayList<>(List.of("Mouse"))));
        System.out.println("NoSQL read order 7: 1 document -> " + documents.get(0).toJson());

        int documentsUpdated = 0;                                          // the name is copied into every order that has it
        for (OrderDocument document : documents) {
            if (document.items.contains("Mouse")) {
                document.items.replaceAll(item -> item.equals("Mouse") ? "Mouse v2" : item);
                documentsUpdated++;
            }
        }
        System.out.println("NoSQL rename Mouse: documents updated = " + documentsUpdated);
    }
}
