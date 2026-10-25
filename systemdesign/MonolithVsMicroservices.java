package systemdesign;

//Author @dsa.java.hub
import java.util.Arrays;

/**
 * Monolith vs microservices with 4 features: Users, Orders, Payments and Search.
 *
 * 1) Search traffic spikes 3x. A monolith can only be scaled as a whole, so every copy carries all four modules.
 * 2) Then Payments has a crash bug. In a monolith the crash takes the whole process down.
 */
public class MonolithVsMicroservices {

    public static void main(String[] args) {
        String[] features = {"Users", "Orders", "Payments", "Search"};
        int[] instancesNeeded = {1, 1, 1, 3};                    // only Search needs 3 instances

        int copies = Arrays.stream(instancesNeeded).max().getAsInt();
        int monolithModules = copies * features.length;
        int microserviceInstances = Arrays.stream(instancesNeeded).sum();
        System.out.println("search spike: monolith runs " + copies + " full copies = " + monolithModules
                + " module instances; microservices run " + microserviceInstances);

        boolean paymentsCrashed = true;
        int total = 0;
        int monolithServed = 0;
        int microservicesServed = 0;
        for (int i = 0; i < 400; i++) {
            String feature = features[i % 4];                    // requests are spread evenly over the features
            total++;
            if (!paymentsCrashed) monolithServed++;              // one process: a crash anywhere stops every feature
            if (!feature.equals("Payments")) microservicesServed++;   // only the Payments service is down
        }
        System.out.printf("payments crash: monolith serves %d%%, microservices serve %d%%%n",
                100 * monolithServed / total, 100 * microservicesServed / total);
    }
}
