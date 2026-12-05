package AssignmentDec1.smartbank.savings;

import AssignmentDec1.smartbank.accounts.BankAccount;

public class SavingsAccount extends BankAccount {
    //cannot access any of the parents classes fields as they are private;
    public SavingsAccount(String accountNumber, String accountHoldername, String gender, double initialDeposit, int pin){
        super(accountNumber,accountHoldername,gender,initialDeposit,pin);
        annualInterestRate = 0.1;
    }

    @Override
    public void calculateAnnuaInterest(int pin) {
        super.calculateAnnuaInterest(pin);
    }
}
