package collections;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * List.of vs Collections.unmodifiableList.
 *
 *  - List.of(...) is truly immutable: it owns its elements, nobody can change it, and it rejects null.
 *  - Collections.unmodifiableList(list) is only a read-only VIEW of another list. You cannot change
 *    the list through the view, but whoever holds the original list can, and the view shows those
 *    changes immediately. (List.copyOf(list) makes a real immutable snapshot.)
 */
public class ListOfVsUnmodifiableList {

    public static void main(String[] args) {
        List<String> original = new ArrayList<>(List.of("a", "b"));
        List<String> immutable = List.of("a", "b");
        List<String> view = Collections.unmodifiableList(original);
        List<String> snapshot = List.copyOf(original);

        try {
            immutable.add("x");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of(...).add(\"x\")             -> UnsupportedOperationException");
        }
        try {
            view.add("x");
        } catch (UnsupportedOperationException e) {
            System.out.println("unmodifiableList(...).add(\"x\")    -> UnsupportedOperationException (not through the view)");
        }

        original.add("c");                                        // changing the ORIGINAL list
        System.out.println("after original.add(\"c\"):");
        System.out.println("  original            : " + original);
        System.out.println("  unmodifiableList view: " + view + "   <- changed under you");
        System.out.println("  List.copyOf snapshot : " + snapshot + "        <- unchanged");
        System.out.println("  List.of              : " + immutable + "        <- unchanged");

        try {
            List.of("a", null);
        } catch (NullPointerException e) {
            System.out.println("List.of(\"a\", null)                -> NullPointerException (List.of rejects null)");
        }
        List<String> withNull = Collections.unmodifiableList(new ArrayList<>(java.util.Arrays.asList("a", null)));
        System.out.println("unmodifiableList with a null inside -> " + withNull + " (allowed)");
    }
}
