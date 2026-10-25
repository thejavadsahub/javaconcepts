package collections;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

/**
 * Fail-fast iterators and ConcurrentModificationException.
 *
 * An ArrayList counts its structural changes in a field called modCount. Every iterator remembers the
 * count it started with, and checks it on each next(). If you add or remove from the list while a
 * for-each loop is running, the counts no longer match and next() throws immediately ("fail fast")
 * instead of silently skipping elements. The throwing line is the for-each line itself, because
 * the loop calls iterator.next() there.
 */
public class FailFastIteratorDemo {

    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Alice", "Bob", "Charlie", "Dave"));

        try {
            for (String name : names) {                         // <- the exception is thrown on this line
                if (name.equals("Bob")) {
                    names.remove(name);                          // changes modCount behind the iterator's back
                }
            }
        } catch (ConcurrentModificationException e) {
            StackTraceElement where = null;
            for (StackTraceElement frame : e.getStackTrace()) {
                if (frame.getClassName().equals(FailFastIteratorDemo.class.getName())) {
                    where = frame;                               // the first frame that is our own code
                    break;
                }
            }
            System.out.println("broken loop: " + e.getClass().getSimpleName() + " thrown at "
                    + where.getFileName() + ":" + where.getLineNumber() + " (the for-each line)");
            System.out.println("            list is now " + names);
        }

        // Fix 1: remove through the iterator itself, so the iterator knows about the change.
        List<String> fix1 = new ArrayList<>(List.of("Alice", "Bob", "Charlie", "Dave"));
        Iterator<String> iterator = fix1.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals("Bob")) iterator.remove();
        }
        System.out.println("fix 1, Iterator.remove(): " + fix1);

        // Fix 2: let the collection do the loop (removeIf), shortest and clearest.
        List<String> fix2 = new ArrayList<>(List.of("Alice", "Bob", "Charlie", "Dave"));
        fix2.removeIf(name -> name.equals("Bob"));
        System.out.println("fix 2, removeIf():        " + fix2);
    }
}
