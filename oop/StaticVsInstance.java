package oop;

//Author @dsa.java.hub
public class StaticVsInstance {

    static class Employee {
        static int count = 0;   // one copy, shared by every Employee
        final int id;           // one copy per object
        final String name;

        Employee(String name) {
            this.name = name;
            count++;
            this.id = count;
            System.out.println("Created " + name + " -> id=" + id + ", count=" + count);
        }
    }

    public static void main(String[] args) {
        Employee a = new Employee("Asha");
        Employee b = new Employee("Ben");
        Employee c = new Employee("Chen");

        System.out.println("--- after creating all three ---");
        for (Employee e : new Employee[]{a, b, c}) {
            System.out.println(e.name + " | instance id=" + e.id + " | static count=" + Employee.count);
        }
    }
}
