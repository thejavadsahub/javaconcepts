package oop;

//Author @dsa.java.hub
public class EqualsHashCodeContract {

    static class Money {
        private final long cents;
        private final String currency;

        Money(long cents, String currency) {
            this.cents = cents;
            this.currency = currency;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Money)) return false;
            Money other = (Money) o;
            return cents == other.cents && currency.equals(other.currency);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(cents, currency);
        }

        @Override
        public String toString() {
            return String.format("%d.%02d %s", cents / 100, cents % 100, currency);
        }
    }

    public static void main(String[] args) {
        Money a = new Money(1050, "USD");
        Money b = new Money(1050, "USD");

        System.out.println("a == b:               " + (a == b));
        System.out.println("a.equals(b):          " + a.equals(b));
        System.out.println("same hashCode:        " + (a.hashCode() == b.hashCode()));

        java.util.Set<Money> set = new java.util.HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println("HashSet size:         " + set.size());

        java.util.Map<Money, String> map = new java.util.HashMap<>();
        map.put(a, "first");
        map.put(b, "second");
        System.out.println("HashMap size:         " + map.size() + ", value for " + a + " = " + map.get(a));
    }
}
