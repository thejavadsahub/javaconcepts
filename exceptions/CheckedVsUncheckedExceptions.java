package exceptions;

//Author @dsa.java.hub
public class CheckedVsUncheckedExceptions {

    // Checked: the compiler forces every caller to catch it or declare it too
    static String readFile(String path) throws java.io.IOException {
        return java.nio.file.Files.readString(java.nio.file.Path.of(path));
    }

    // Unchecked: no throws clause needed, the compiler doesn't force anyone to handle it
    static int divide(int a, int b) {
        return a / b;
    }

    public static void main(String[] args) {
        try {
            readFile("missing.txt");
        } catch (java.io.IOException e) {
            System.out.println("Checked   -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        try {
            divide(10, 0);
        } catch (ArithmeticException e) {
            System.out.println("Unchecked -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // readFile("missing.txt"); // this would not compile without try/catch or a throws clause: unreported exception IOException; must be caught or declared to be thrown
        // divide(10, 0);           // compiles fine with no handling (it just fails at runtime if nobody catches it)
    }
}
