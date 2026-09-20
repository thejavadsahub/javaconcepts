package oop;

//Author @dsa.java.hub
public class OverloadingVsOverriding {

    static class Calculator {
        int add(int a, int b) {
            return a + b;
        }

        int add(int a, int b, int c) {
            return a + b + c;
        }

        double add(double a, double b) {
            return a + b;
        }

        String show(Object o) {
            return "show(Object)";
        }

        String show(String s) {
            return "show(String)";
        }
    }

    static class Parent {
        String speak() {
            return "Parent speaking";
        }
    }

    static class Child extends Parent {
        @Override
        String speak() {
            return "Child speaking";
        }
    }

    public static void main(String[] args) {
        Calculator calc = new Calculator();

        System.out.println("[Overloading] add(2, 3)       = " + calc.add(2, 3));
        System.out.println("[Overloading] add(2, 3, 4)    = " + calc.add(2, 3, 4));
        System.out.println("[Overloading] add(2.5, 3.5)   = " + calc.add(2.5, 3.5));

        // chosen at COMPILE time from the reference type, not the real object
        Object o = "hello";
        System.out.println("[Overloading] show(Object o)  = " + calc.show(o));
        System.out.println("[Overloading] show(\"hello\")   = " + calc.show("hello"));

        // chosen at RUNTIME from the real object, not the reference type
        Parent p = new Child();
        System.out.println("[Overriding]  p.speak()       = " + p.speak());
    }
}
