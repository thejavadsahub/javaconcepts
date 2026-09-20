package oop;

//Author @dsa.java.hub
public class FinalKeywordDemo {

    static class Base {
        final String identify() {
            return "Base.identify() - final, cannot be overridden";
        }

        String greet() {
            return "Base.greet() - can be overridden";
        }
    }

    static class Child extends Base {
        @Override
        String greet() {
            return "Child.greet() - overridden";
        }

        // @Override String identify() { return "..."; }
        // this would not compile: identify() in Child cannot override identify() in Base; overridden method is final
    }

    static final class Config {
        String env() {
            return "prod";
        }
    }

    // static class ExtendedConfig extends Config {}
    // this would not compile: cannot inherit from final Config

    public static void main(String[] args) {
        final int maxAttempts = 3;
        System.out.println("maxAttempts = " + maxAttempts);
        // maxAttempts = 5;
        // this would not compile: cannot assign a value to final variable maxAttempts

        Child child = new Child();
        System.out.println(child.identify());
        System.out.println(child.greet());

        System.out.println("Config.env() = " + new Config().env());
    }
}
