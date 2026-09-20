package functional;

//Author @dsa.java.hub
public class StreamsApiBasics {

    public static void main(String[] args) {
        java.util.List<Integer> numbers = java.util.List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        java.util.List<Integer> evenSquares = numbers.stream()
                .filter(n -> n % 2 == 0)   // keep only even numbers
                .map(n -> n * n)           // square each one
                .collect(java.util.stream.Collectors.toList());

        System.out.println("Original: " + numbers);
        System.out.println("Result:   " + evenSquares);
    }
}
