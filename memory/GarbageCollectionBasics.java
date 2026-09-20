package memory;

//Author @dsa.java.hub
public class GarbageCollectionBasics {

    static class Data {
        int[] payload = new int[1000];
    }

    public static void main(String[] args) {
        Data data = new Data();
        java.lang.ref.WeakReference<Data> weak = new java.lang.ref.WeakReference<>(data);

        System.out.println("Strong reference exists, weak.get() != null: " + (weak.get() != null));

        data = null; // last strong reference is gone, the object is now eligible for collection

        // System.gc() is only a hint to the JVM, not a guarantee,
        // but in practice this pattern reliably triggers collection here.
        System.gc();

        System.out.println("After data = null and System.gc(), weak.get() = " + weak.get());
    }
}
