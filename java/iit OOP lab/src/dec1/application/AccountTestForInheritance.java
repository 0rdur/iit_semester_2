package dec1.application;


import dec1.smartbank.account.Account;
import dec1.smartbank.specialAccounts.SavingsAccount;

public class AccountTestForInheritance {
    public static void main(String[] args) {
        SavingsAccount savings = new SavingsAccount(100000);
        savings.displayInterest();

        Account account = new Account(50000);
        account.deposit(10000);
        System.out.println("mobile app balance is: $"+account.getBalance());
    }
}
