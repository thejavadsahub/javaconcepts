package fundamentals;

//Author @dsa.java.hub
public class GenericsBasicsDemo {

    static class Box<T> {
        private final T value;

        Box(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }
    }

    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    public static void main(String[] args) {
        Box<Integer> intBox = new Box<>(42);
        Box<String> stringBox = new Box<>("hello");

        int number = intBox.get();       // no cast needed
        String text = stringBox.get();   // no cast needed
        System.out.println("Box<Integer> holds: " + number);
        System.out.println("Box<String> holds:  " + text);

        // Box<Integer> wrong = new Box<>("text"); // this would not compile: incompatible types, a String can't go into a Box<Integer>

        System.out.println("max(3, 7)              = " + max(3, 7));
        System.out.println("max(\"apple\", \"banana\") = " + max("apple", "banana"));
    }
}
