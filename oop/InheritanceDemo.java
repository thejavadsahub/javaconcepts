package oop;

//Author @dsa.java.hub
public class InheritanceDemo {

    static class Vehicle {
        protected final String brand;

        Vehicle(String brand) {
            this.brand = brand;
        }

        void start() {
            System.out.println(brand + " engine started  <- defined in Vehicle");
        }
    }

    static class Car extends Vehicle {
        Car(String brand) {
            super(brand);
        }

        void openTrunk() {
            System.out.println(brand + " trunk opened    <- defined in Car");
        }
    }

    public static void main(String[] args) {
        Car car = new Car("Toyota");

        car.start();      // inherited from Vehicle, Car never declared it
        car.openTrunk();  // Car's own method
    }
}
