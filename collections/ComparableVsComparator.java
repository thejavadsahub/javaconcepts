package collections;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Comparable vs Comparator.
 * Comparable: the class itself defines ONE natural order (compareTo).
 * Comparator: a separate object defines any other order you need, without touching the class.
 */
public class ComparableVsComparator {

    record Student(String name, int marks, int age) implements Comparable<Student> {

        @Override
        public int compareTo(Student other) {
            return Integer.compare(marks, other.marks);          // natural order: by marks, lowest first
        }

        @Override
        public String toString() {
            return name + "(" + marks + ")";
        }
    }

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student("Ravi", 82, 21),
                new Student("Asha", 95, 22),
                new Student("Kiran", 76, 20),
                new Student("Meera", 88, 23),
                new Student("Dev", 82, 19));

        List<Student> list = new ArrayList<>(students);
        Collections.sort(list);                                  // uses compareTo
        System.out.println("Comparable (marks):      " + list);

        list = new ArrayList<>(students);
        list.sort(Comparator.comparing(Student::name));          // a Comparator for a different order
        System.out.println("Comparator by name:      " + list);

        list = new ArrayList<>(students);
        list.sort(Comparator.comparingInt(Student::marks).reversed().thenComparing(Student::name));
        System.out.println("marks desc, then name:   " + list);
    }
}
