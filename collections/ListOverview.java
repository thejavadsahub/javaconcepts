package collections;

//Author @dsa.java.hub
public class ListOverview {

    public static void main(String[] args) {
        java.util.List<Integer> arrayList = new java.util.ArrayList<>();
        java.util.List<Integer> linkedList = new java.util.LinkedList<>();

        for (int i = 0; i < 5; i++) {
            arrayList.add(i * 10);
            linkedList.add(i * 10);
        }

        System.out.println("ArrayList:  " + arrayList);
        System.out.println("LinkedList: " + linkedList);

        System.out.println("ArrayList get(2):  " + arrayList.get(2) + " (backed by array, O(1) random access)");
        System.out.println("LinkedList get(2): " + linkedList.get(2) + " (must walk the chain, O(n) random access)");

        arrayList.add(0, 99);
        linkedList.add(0, 99);
        System.out.println("After insert at head:");
        System.out.println("ArrayList:  " + arrayList + " (shifts every element right, O(n))");
        System.out.println("LinkedList: " + linkedList + " (just relinks the head, O(1))");
    }
}
