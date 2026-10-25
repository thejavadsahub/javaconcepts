package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Leader-follower replication with failover.
 * Writes go to the leader and are copied to the followers. When the leader crashes, the most
 * up-to-date follower is promoted. The old leader later rejoins as a follower and catches up.
 */
public class ReplicationSim {

    static class Node {
        final String name;
        final List<String> log = new ArrayList<>();       // the writes this node has stored
        boolean up = true;

        Node(String name) {
            this.name = name;
        }
    }

    static void write(Node leader, List<Node> followers, String value) {
        leader.log.add(value);
        for (Node follower : followers) follower.log.add(value);     // replicate to every follower
    }

    static String sizes(Node... nodes) {
        StringBuilder sb = new StringBuilder();
        for (Node node : nodes) sb.append(node.name).append('=').append(node.log.size()).append(' ');
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        Node n0 = new Node("N0");
        Node n1 = new Node("N1");
        Node n2 = new Node("N2");
        Node leader = n0;
        List<Node> followers = new ArrayList<>(List.of(n1, n2));

        for (int i = 1; i <= 5; i++) write(leader, followers, "w" + i);
        System.out.println("after 5 writes: " + sizes(n0, n1, n2) + " leader=" + leader.name);

        leader.up = false;
        System.out.println("leader " + leader.name + " crashed; write w6 rejected (no leader)");

        // failover: promote the follower that has stored the most writes
        Node promoted = followers.stream()
                .filter(f -> f.up)
                .max(Comparator.comparingInt(f -> f.log.size()))
                .get();
        Node oldLeader = leader;
        followers.remove(promoted);
        leader = promoted;
        System.out.println("promoted " + leader.name + " (log " + leader.log.size() + ")");

        for (int i = 7; i <= 8; i++) write(leader, followers, "w" + i);
        System.out.println("2 writes on new leader: " + sizes(n0, n1, n2));

        // the old leader comes back, copies the writes it missed, and becomes a follower
        oldLeader.up = true;
        followers.add(oldLeader);
        for (int i = oldLeader.log.size(); i < leader.log.size(); i++) {
            oldLeader.log.add(leader.log.get(i));
        }
        System.out.println("old leader rejoined as follower and caught up: " + sizes(n0, n1, n2) + " leader=" + leader.name);
    }
}
