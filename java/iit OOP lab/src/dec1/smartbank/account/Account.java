package dec1.smartbank.account;


public class Account {
    private double balance;

    public Account(double balance) {
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }

    protected double calculateInterest(double rate) {
        return balance * rate / 100;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

}
