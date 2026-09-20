package exceptions;

//Author @dsa.java.hub
public class CustomExceptionAndTryWithResources {

    static class InvalidAgeException extends Exception {
        InvalidAgeException(String message) {
            super(message);
        }
    }

    static void validateAge(int age) throws InvalidAgeException {
        if (age < 0) {
            throw new InvalidAgeException("Age cannot be negative: " + age);
        }
        System.out.println("Age " + age + " is valid");
    }

    static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name) {
            this.name = name;
            System.out.println("Opening " + name);
        }

        void doWork(boolean fail) {
            System.out.println("Working with " + name);
            if (fail) {
                throw new IllegalStateException("something went wrong while working");
            }
        }

        @Override
        public void close() {
            System.out.println("Closing " + name + " (automatically)");
        }
    }

    public static void main(String[] args) {
        try {
            validateAge(25);
            validateAge(-5);
        } catch (InvalidAgeException e) {
            System.out.println("Caught custom exception: " + e.getMessage());
        }

        System.out.println("--- try-with-resources, normal run ---");
        try (Resource r = new Resource("DB connection")) {
            r.doWork(false);
        }
        System.out.println("After the try block");

        System.out.println("--- try-with-resources, exception inside ---");
        try (Resource r = new Resource("File handle")) {
            r.doWork(true);
        } catch (IllegalStateException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
