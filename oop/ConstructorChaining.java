package oop;

//Author @dsa.java.hub
public class ConstructorChaining {

    static class Person {
        protected final String name;
        protected final int age;

        Person(String name) {
            this(name, 0);
            System.out.println("Person(name): " + name);
        }

        Person(String name, int age) {
            this.name = name;
            this.age = age;
            System.out.println("Person(name, age): " + name + ", " + age);
        }
    }

    static class Student extends Person {
        private final String school;

        Student(String name) {
            this(name, "Unknown School");
            System.out.println("Student(name): " + name);
        }

        Student(String name, String school) {
            super(name);
            this.school = school;
            System.out.println("Student(name, school): " + name + ", " + school);
        }
    }

    public static void main(String[] args) {
        System.out.println("new Student(\"Asha\") runs constructors in this order:");
        new Student("Asha");
    }
}
