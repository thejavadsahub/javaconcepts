package systemdesign;

//Author @dsa.java.hub

/**
 * Chat delivery ticks: sent, delivered, read.
 *
 *  1 tick   SENT       the server received the message and stored it
 *  2 ticks  DELIVERED  the recipient's device received it and told the server (an acknowledgement)
 *  2 blue   READ       the recipient opened the chat; the app tells the server, the server tells the sender
 * The server keeps one record per message with a status and a timestamp per step, and it holds the
 * message until the recipient's phone comes online. Times are simulated seconds.
 */
public class ChatDeliveryTicks {

    enum Status { SENT, DELIVERED, READ }

    static class StoredMessage {
        final int id;
        final String text;
        Status status;
        Integer sentAt;
        Integer deliveredAt;
        Integer readAt;

        StoredMessage(int id, String text) {
            this.id = id;
            this.text = text;
        }

        String ticks() {
            return switch (status) {
                case SENT -> "1 grey tick";
                case DELIVERED -> "2 grey ticks";
                case READ -> "2 BLUE ticks";
            };
        }

        void print(int time, String event) {
            System.out.printf("t=%2ds %-46s sender sees: %-13s server stored: status=%s sentAt=%s deliveredAt=%s readAt=%s%n",
                    time, event, ticks(), status, sentAt, deliveredAt, readAt);
        }
    }

    public static void main(String[] args) {
        StoredMessage message = new StoredMessage(1, "hi, are you free?");

        message.status = Status.SENT;
        message.sentAt = 0;
        message.print(0, "Asha sends \"" + message.text + "\"; Ben's phone is OFFLINE");

        message.print(30, "...30 s pass: the server keeps the message");

        message.status = Status.DELIVERED;
        message.deliveredAt = 45;
        message.print(45, "Ben's phone comes online and receives it");

        message.status = Status.READ;
        message.readAt = 60;
        message.print(60, "Ben opens the chat");
    }
}
