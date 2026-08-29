package collections;

//Author @dsa.java.hub
public class HashMapInternals {

    // HashMap stores entries in buckets chosen by key.hashCode().
    // Two keys that are equal() MUST produce the same hashCode(),
    // otherwise the map can't reliably find them again.
    static class Point {
        int x, y;
        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return this.x == p.x && this.y == p.y;
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + ")";
        }
    }

    public static void main(String[] args) {
        java.util.Map<Point, String> map = new java.util.HashMap<>();
        map.put(new Point(1, 2), "first");

        // A different object, but same x/y and same overridden equals/hashCode -> treated as the same key.
        String lookup = map.get(new Point(1, 2));
        System.out.println("Lookup with a new but equal Point object: " + lookup);

        map.put(new Point(1, 2), "overwritten");
        System.out.println("Map size after 'duplicate' key insert: " + map.size());
        System.out.println("Value now: " + map.get(new Point(1, 2)));
    }
}
