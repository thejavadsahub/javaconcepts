package oop;

//Author @dsa.java.hub
public class EnumsDemo {

    enum OrderStatus {
        PLACED("Order received", 3),
        PACKED("Packed at warehouse", 2),
        SHIPPED("On the way", 1),
        DELIVERED("At your door", 0);

        private final String description;
        private final int daysLeft;

        OrderStatus(String description, int daysLeft) {
            this.description = description;
            this.daysLeft = daysLeft;
        }

        OrderStatus nextStatus() {
            return values()[Math.min(ordinal() + 1, values().length - 1)];
        }

        @Override
        public String toString() {
            return name() + " -> " + description + " (" + daysLeft + " day(s) left) | next: " + nextStatus().name();
        }
    }

    public static void main(String[] args) {
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(status);
        }

        OrderStatus current = OrderStatus.valueOf("SHIPPED");
        switch (current) {
            case PLACED:
                System.out.println("Action: pack the order");
                break;
            case PACKED:
                System.out.println("Action: hand over to courier");
                break;
            case SHIPPED:
                System.out.println("Action: send tracking update");
                break;
            case DELIVERED:
                System.out.println("Action: ask for a review");
                break;
        }
    }
}
