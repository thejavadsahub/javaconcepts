package oop;

//Author @dsa.java.hub
public class ImmutableClassDemo {

    static final class Profile {
        private final String username;
        private final java.util.List<String> hobbies;

        Profile(String username, java.util.List<String> hobbies) {
            this.username = username;
            this.hobbies = java.util.List.copyOf(hobbies); // defensive copy: later changes to the caller's list can't leak in
        }

        java.util.List<String> getHobbies() {
            return hobbies; // already an unmodifiable copy, safe to hand out
        }

        Profile withUsername(String newUsername) {
            return new Profile(newUsername, hobbies); // wither: returns a NEW instance, never mutates this one
        }

        @Override
        public String toString() {
            return "Profile[username=" + username + ", hobbies=" + hobbies + "]";
        }
    }

    public static void main(String[] args) {
        java.util.List<String> hobbies = new java.util.ArrayList<>(java.util.List.of("chess", "coding"));
        Profile original = new Profile("asha", hobbies);

        hobbies.add("gaming"); // caller mutates its own list afterwards
        System.out.println("After caller's list changed: " + original);

        Profile renamed = original.withUsername("asha_dev");
        System.out.println("Original: " + original);
        System.out.println("Renamed:  " + renamed);

        try {
            original.getHobbies().add("hacking");
        } catch (UnsupportedOperationException e) {
            System.out.println("getHobbies().add(...) -> UnsupportedOperationException");
        }
    }
}
