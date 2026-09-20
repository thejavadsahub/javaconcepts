package oop;

//Author @dsa.java.hub
public class PolymorphismDemo {

    static class Animal {
        String makeSound() {
            return "...";
        }
    }

    static class Dog extends Animal {
        @Override
        String makeSound() {
            return "Woof";
        }
    }

    static class Cat extends Animal {
        @Override
        String makeSound() {
            return "Meow";
        }
    }

    static class Cow extends Animal {
        @Override
        String makeSound() {
            return "Moo";
        }
    }

    public static void main(String[] args) {
        Animal[] animals = {new Dog(), new Cat(), new Cow()};

        for (Animal animal : animals) {
            // same call, same Animal reference type - the real object decides which override runs
            System.out.println(animal.getClass().getSimpleName() + " says " + animal.makeSound());
        }
    }
}
