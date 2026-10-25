package systemdesign;

//Author @dsa.java.hub

/**
 * CAP theorem: two replicas of the value x. During a network partition node 2 cannot hear node 1.
 * A CP system refuses to answer on the cut-off node (it stays consistent but gives up availability).
 * An AP system answers with its local, possibly stale copy (it stays available but gives up consistency).
 */
public class CapTheoremSim {

    enum Mode { CP, AP }

    static class Cluster {
        final Mode mode;
        int node1 = 7;
        int node2 = 7;
        boolean partitioned;

        Cluster(Mode mode) {
            this.mode = mode;
        }

        void write(int value) {
            node1 = value;
            if (!partitioned) node2 = value;             // replication only works while the network is up
        }

        String readNode2() {
            if (partitioned && mode == Mode.CP) return "ERROR 503 (unavailable)";
            String stale = node2 != node1 ? " (stale, node 1 has " + node1 + ")" : "";
            return "x = " + node2 + stale;
        }

        void heal() {
            partitioned = false;
            node2 = node1;                               // the replicas sync up again
        }
    }

    public static void main(String[] args) {
        for (Mode mode : Mode.values()) {
            Cluster cluster = new Cluster(mode);

            cluster.write(5);
            System.out.println(mode + " normal write 5 -> node2 " + cluster.readNode2());

            cluster.partitioned = true;
            cluster.write(7);
            System.out.println(mode + " partition, write 7 -> read node2: " + cluster.readNode2());

            cluster.heal();
            System.out.println(mode + " healed -> read node2: " + cluster.readNode2());
        }
    }
}
