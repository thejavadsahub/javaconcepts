package oop;

//Author @dsa.java.hub
public class InterfaceVsAbstractClass {

    interface Flyable {
        String fly();
    }

    interface Swimmable {
        String swim();
    }

    // A class can implement MANY interfaces...
    static class Duck implements Flyable, Swimmable {
        @Override
        public String fly() {
            return "Duck is flying";
        }

        @Override
        public String swim() {
            return "Duck is swimming";
        }
    }

    static abstract class Employee {
        protected final String name;

        Employee(String name) {
            this.name = name;
        }

        abstract String work();

        String describe() {
            return name + " (" + getClass().getSimpleName() + ") is " + work();
        }
    }

    // ...but can extend only ONE class
    static class Manager extends Employee {
        Manager(String name) {
            super(name);
        }

        @Override
        String work() {
            return "leading the team";
        }
    }

    // static class Hybrid extends Employee, Object {} // this would not compile: a class can only extend one class

    public static void main(String[] args) {
        Duck duck = new Duck();
        Flyable flyer = duck;      // same object seen as two different types
        Swimmable swimmer = duck;
        System.out.println(flyer.fly());
        System.out.println(swimmer.swim());

        Manager manager = new Manager("Priya");
        System.out.println(manager.describe());
    }
}
