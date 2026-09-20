package memory;

//Author @dsa.java.hub
public class StackVsHeapDemo {

    static class Person {
        String name;

        Person(String name) {
            this.name = name;
        }
    }

    static void changePrimitive(int x) {
        x = 99; // modifies the method's own copy on its stack frame
        System.out.println("  inside changePrimitive: x = " + x);
    }

    static void changeObject(Person p) {
        p.name = "Changed"; // follows the reference to the shared object on the heap
        System.out.println("  inside changeObject: p.name = " + p.name);
    }

    static void reassignReference(Person p) {
        p = new Person("Brand new"); // only the local copy of the reference now points elsewhere
        System.out.println("  inside reassignReference: p.name = " + p.name);
    }

    public static void main(String[] args) {
        int number = 10;
        System.out.println("Primitive (stack), before: number = " + number);
        changePrimitive(number);
        System.out.println("Primitive (stack), after:  number = " + number + "  <- unchanged");

        Person person = new Person("Asha");
        System.out.println("Object (heap), before: person.name = " + person.name);
        changeObject(person);
        System.out.println("Object (heap), after:  person.name = " + person.name + "  <- change IS visible");

        reassignReference(person);
        System.out.println("After reassigning the reference inside: person.name = " + person.name + "  <- caller's reference untouched");
    }
}
