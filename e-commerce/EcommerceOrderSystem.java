
enum OrderStatus {
    PLACED,
    PACKED,
    SHIPPED,
    DELIVERED
}

class PairItem<K, V> {
    private final K key;
    private final V val;

    PairItem(K key, V val) {
        this.key = key;
        this.val = val;
    }

    K getKey() {
        return key;
    }

    V getVal() {
        return val;
    }
}

class OrderHolder<T> {
    private final T data;

    OrderHolder(T data) {
        this.data = data;
    }

    T getData() {
        return data;
    }
}

public class EcommerceOrderSystem {

    public static void main(String[] args) {

        // Creating a generic product pair
        PairItem<String, Double> product =
                new PairItem<>("SKU-PHONE", 24999.0);

        Integer qty = 2;             // Autoboxing
        Double taxFactor = 1.18;     // Autoboxing
        Boolean insured = Boolean.TRUE;

        // Calculating the total amount
        double total = product.getVal() * qty * taxFactor
                + (insured ? 149.0 : 0.0); // Unboxing

        // Storing the order summary
        OrderHolder<String> summary = new OrderHolder<>(
                product.getKey() + " x" + qty + " = INR "
                        + String.format("%.2f", total)
        );

        // Retrieving the order status
        OrderStatus st = OrderStatus.valueOf("PACKED");

        // Displaying order information
        System.out.println(summary.getData() + " | Status: " + st);

        // Displaying all order stages
        for (OrderStatus s : OrderStatus.values()) {
            System.out.println("  Stage: " + s);
        }
    }
}
