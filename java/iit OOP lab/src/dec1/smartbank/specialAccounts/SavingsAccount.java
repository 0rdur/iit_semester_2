package dec1.smartbank.specialAccounts;

import dec1.smartbank.account.Account;

    public class SavingsAccount extends Account {

        public SavingsAccount(double balance) {
            super(balance);
        }
//prtected korle acceess korte partona
        public void displayInterest() {
            double interest = calculateInterest(5); // Allowed through inheritance
            System.out.println("Account Balance: " + getBalance());
            System.out.println("Annual Interest: " + interest);
        }

    }
