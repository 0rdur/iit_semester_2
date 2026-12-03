package dec1.smartbank.BoroAccount;

public class Account {
    private String accountNumber;
    private String accountHolder;
    private double balance;
    private int pin;

    public Account(String accountNumber, String accountHolder, double balance, int pin) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = balance;
        this.pin = pin;
    }
    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance(int enteredPin) {
        if (enteredPin == pin) {
            return balance;
        }
        System.out.println("Invalid PIN!");
        return -1;
    }

    public void changePin(int oldPin, int newPin) {
        if (oldPin == pin && newPin >= 1000 && newPin <= 9999) {
            pin = newPin;
            System.out.println("PIN changed successfully.");
        } else {
            System.out.println("Invalid PIN or new PIN.");
        }
    }
 public void verifyAccount() {
    System.out.println("Account verification completed.");
  }

}

