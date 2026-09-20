package oop;

//Author @dsa.java.hub
public class ThisVsSuper {

    static class Person {
        protected String name;

        Person(String name) {
            this.name = name; // this.name = the field, name = the parameter
        }

        String describe() {
            return "Person: " + name;
        }
    }

    static class Student extends Person {
        private final String school;

        Student(String name, String school) {
            super(name);
            this.school = school;
        }

        @Override
        String describe() {
            return super.describe() + ", studies at " + school; // parent's version first, then our own addition
        }
    }

    static class WithoutThis {
        String name;

        WithoutThis(String name) {
            name = name; // parameter assigned to itself, the field is never touched
        }
    }

    public static void main(String[] args) {
        System.out.println("this.name = name  -> " + new Person("Asha").describe());
        System.out.println("name = name       -> field is " + new WithoutThis("Asha").name);
        System.out.println("super.describe()  -> " + new Student("Asha", "MIT").describe());
    }
}
