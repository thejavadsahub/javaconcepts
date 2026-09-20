package oop;

//Author @dsa.java.hub
public class EncapsulationDemo {

    static class BankAccount {
        private int balance;

        int getBalance() {
            return balance;
        }

        void setBalance(int newBalance) {
            if (newBalance < 0) {
                System.out.println("Rejected: balance cannot be negative (tried " + newBalance + ")");
                return;
            }
            balance = newBalance;
            System.out.println("Balance updated to " + balance);
        }
    }

    public static void main(String[] args) {
        BankAccount account = new BankAccount();

        account.setBalance(250);   // valid, accepted
        account.setBalance(-500);  // invalid, rejected by the setter

        System.out.println("Final balance: " + account.getBalance());

        // account.balance = -500; // this would not compile from any other class: balance has private access in BankAccount
    }
}
