package AssignmentDec1.smartbank.accounts;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BankAccount {
    private String accountNumber;
    private String accountHoldername;
    private String gender;
    private double balance;
    private double transactionLimit;
    private int pin;
    protected double annualInterestRate;
    private List<TransactionRecord> transactionRecord = new ArrayList<>();



    public BankAccount(String accountNumber, String accountHoldername, String gender, double initialDeposit, int pin) {
        this.accountHoldername = accountHoldername;
        this.accountNumber = accountNumber;
        this.gender = gender;
        this.balance = setInitialDeposit(initialDeposit);
        setPin(pin);
        setTransactionLimit(gender);
        //transactionRecord.add("\n********** This Is The Transaction Log For The Account: "+this.accountHoldername+" **********");
        // this.annualInterestRate = annualInterestRate;
        this.annualInterestRate = 0.05;
    }

    private void setAccountNumberAndHolder(String accountHoldername, String accountNumber) {
        if (accountHoldername != null && !accountHoldername.isBlank()) this.accountHoldername = accountHoldername;
        else {
            System.out.println("enter The name properly");
            Scanner sc = new Scanner(System.in);
            accountHoldername = sc.nextLine();
            setAccountNumberAndHolder(accountHoldername, accountNumber);
        }

        if (accountNumber != null && !accountNumber.isBlank()) this.accountNumber = accountNumber;
        else {
            System.out.println("enter The account number properly");
            Scanner sc = new Scanner(System.in);
            accountNumber = sc.nextLine();
            setAccountNumberAndHolder(accountHoldername, accountNumber);
        }

    }

    private double setInitialDeposit(double initialDeposit) {
        if (initialDeposit >= 100) return initialDeposit;
        else {
            System.out.println("The minimum deposit requirment was not made. Your Balance will be set to $0");
            return 0;
        }
    }

    private void setTransactionLimit(String gender) {
        if (gender.equalsIgnoreCase("Female")) this.transactionLimit = 5000;
        else this.transactionLimit = 4500;
        return;
    }

    //recursively deals with the pin issue;
    private void setPin(int pin) {
        if (pin > 999 && pin / 10000 == 0) {
            this.pin = pin;
        }
        if (pin < 999) {
            Scanner sc = new Scanner(System.in);
            System.out.println("the pin has to be 4 digits. Enter it again");
            pin = sc.nextInt();
            setPin(pin);
        } else if (pin > 9999) {
            System.out.println("(The pin has to be 4 digits long. Only the first 4 digits will be counted)");
            setPin(pin / 10);
        }
    }

    private void createLog(double amount, String what, String accountHoldername) {
        transactionRecord.add(new TransactionRecord(what, amount,accountHoldername));
    }

    //===================================== public methods start here========================================
    public String getAccNo() {
        return this.accountNumber;
    }

    public void calculateAnnuaInterest(int pin){
        if (pin != this.pin)
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
        else {
            System.out.println("The Annual Interest Would be: $"+this.balance*this.annualInterestRate);
        }

    }

    public void getAccountSummary(int pin) {
        if (pin != this.pin)
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
        else {
            System.out.println("--------------------ACCOUNT---SUMMARY----------------------\nAccount Name: " + this.accountHoldername + "\nGender: " + this.gender + "\nAccount no: " + this.accountNumber + "\nCurrent Balance: $" + this.balance + "\nTransaction Limit: $" + this.transactionLimit + "\n-----------------------------------------------------------\n");
        }
    }

    public void getBalance(int pin) {
        if (pin == this.pin)
            System.out.println("The balance of " + this.accountHoldername + " is : $" + this.balance);
        else
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
    }

    public void deposit(double amount, int pin) {
        if (pin != this.pin)
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
        else {
            if (amount > 0 && amount < 20000) {
                balance += amount;
                System.out.println("Success: Deposited $" + amount + " in the account: " + this.accountHoldername + "\n");
                createLog(amount, "deposit",this.accountHoldername);
            } else {
                System.out.println("Error: Deposit amount must be greater than $0 and less than $20000");
            }
        }
    }

    public void withdraw(double amount, int pin) {
        if (pin != this.pin)
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
        else {
            if (amount > 0 && amount <= balance && this.transactionLimit > amount) {
                balance -= amount;
                System.out.println("Success: Withdrew $" + amount + " from the account: " + this.accountHoldername + "\n");
                createLog(amount, "withdraw", this.accountHoldername);
            } else if (amount > balance) {
                System.out.println("Declined: Insufficient funds! Current balance: $" + balance + "\n");
            } else if (amount > this.transactionLimit) {
                System.out.println("Declined: this withdrawal amount is more than the transaction limit: $" + this.transactionLimit + "\n");

            } else
                System.out.println("Error: Invalid withdrawal amount. Please Enter a valid input.\n");

        }
    }

    public void transfer(BankAccount a1, double amount) {
        if (pin != this.pin)
            System.out.println("THE PIN YOU ENTERED WAS WRONG,TRY AGAIN");
        else if (a1 == null || this.equals(a1))
            System.out.println("THE RECEIVING ACCOUNT MUST EXIST AND CANNOT BE THE SAME AS THE SENDING ACCOUNT");
        else {
            if (amount < this.balance && amount < this.transactionLimit && amount > 0) {
                System.out.println("The account " + this.accountHoldername + " has successfully transferred $" + amount + " to the account " + a1.accountHoldername + "\n");
                this.balance -= amount;
                createLog(amount, "Transferred", this.accountHoldername);
                a1.balance += amount;
                createLog(amount, "recieved", a1.accountHoldername);
            } else if (amount < this.transactionLimit) {
                System.out.println("The transfer exceeeds the sender: " + this.accountHoldername + " transfer limit: $" + this.transactionLimit + "\n");
            } else if (amount < this.balance) {
                System.out.println("The transfer exceeeds the sender: " + this.accountHoldername + " Current Balance: $" + this.balance + "\n");
            } else {
                System.out.println("Invalid amount. please transfer a valid amount\n");
            }
        }
    }


    public void changePin() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter your old pin: ");
        int pin = sc.nextInt();
        if (pin != this.pin) System.out.println("You Entered the Wrong PIN,Please Try Again");
        else {
            System.out.println("Enter New PIN: ");
            pin = sc.nextInt();
            setPin(pin);
            System.out.println("PIN CHANGED SUCCESSFULLY");
        }
    }

    public void printMiniStatement(int pin) {
        if (pin != this.pin) System.out.println("You Entered the Wrong PIN,Please Try Again");
        else {
            int i = 0;
            for (TransactionRecord t : transactionRecord) {
                System.out.println("Account name: " + t.name + " " + t.addOrReduct + ": $" + t.amount);
            }
        }
    }
}
