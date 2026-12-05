package AssignmentDec1.smartbank.application;

import AssignmentDec1.smartbank.accounts.BankAccount;

import java.util.Scanner;


public class AccountManagement {
    public static void main(String[] args) {
        //hardcoded part
        BankAccount a1 = new BankAccount("1001","Maryam Saeed","Female",10000,1234);
        BankAccount a2 = new BankAccount("1002","Khaled","Male",500000,5678);
        a1.getAccountSummary(1234);
        a2.getAccountSummary(5678);

        a1.deposit(3500,1234);
        a1.withdraw(1500,1234);
        a1.transfer(a2,2000);

        a1.getBalance(1234);
        a2.getBalance(5678);

        a1.printMiniStatement(1234);
        a2.printMiniStatement(5678);

//MENU PART
        BankAccount [] listOfAcc = new BankAccount[100];
        listOfAcc[0] = a1;
        listOfAcc[1] = a2;

        int menu = 0;

        do {
            System.out.println("\n================================================================================================\n==========Entire Your Account no to Access the menu, Enter ABORT to stop the program===========\n================================================================================================");
            Scanner sc = new Scanner(System.in);
            String accNoCheck = sc.nextLine();
            if(accNoCheck.equalsIgnoreCase("abort")) break;

            BankAccount temp = null;
                   temp = search(accNoCheck,listOfAcc);
            if(temp == null) {
                System.out.println("This Account Doesnt Exist ");
                continue;
            }
            while(menu(temp,listOfAcc) != 0);
        }while(true);


    }

    static int menu(BankAccount obj,BankAccount[] listOfacc){
             System.out.println("========== BANGLADESH SMARTBANK ==========");
             System.out.println("1. Deposit\n2. Withdraw\n3. Transfer Funds\n4. Check balance\n5. View Account Summary\n6. Change PIN\n7. View mini Statement\n8. Show Annual Interest\n0. Exit");
             Scanner sc = new Scanner(System.in);
             int choice = sc.nextInt();

             switch (choice){
                 case 1 :
                     System.out.println("enter the amount to deposit");
                     float amount = sc.nextFloat();
                     System.out.println("enter the PIN");
                     int pin = sc.nextInt();
                     obj.deposit(amount,pin);
                     break;
                 case 2:
                     System.out.println("enter the amount to withdraw");
                     amount = sc.nextFloat();
                     System.out.println("enter the PIN");
                     pin = sc.nextInt();
                     obj.withdraw(amount,pin);
                     break;
                 case 3:
                     System.out.println("Enter the AccountNO to which You would like to transfer to");
                     String no = sc.nextLine();
                     BankAccount temp = search(no,listOfacc);
                         System.out.println("enter the amount to Transfer");
                         amount = sc.nextFloat();
                         System.out.println("enter the PIN");
                         pin = sc.nextInt();
                         obj.transfer(temp,amount);
                         break;
                 case 4:
                     System.out.println("enter the PIN");
                     pin = sc.nextInt();
                     obj.getBalance(pin);
                     break;
                 case 5:
                     System.out.println("enter the PIN");
                     pin = sc.nextInt();
                     obj.getAccountSummary(pin);
                     break;
                 case 6:
                     obj.changePin();
                     break;
                 case 7:
                     System.out.println("enter the PIN");
                     pin = sc.nextInt();
                     obj.printMiniStatement(pin);
                     break;
                 case 8:
                     System.out.println("enter the PIN");
                     pin = sc.nextInt();
                     obj.calculateAnnuaInterest(pin);
                     break;
                 case 0:
                     return 0;
             }
                     return 1;
    }

    static BankAccount search(String accno,BankAccount[] listOfAcc){
        BankAccount temp = null;
        int i = 0;
        while(true && listOfAcc[i]!=null){
            if(accno.equals(listOfAcc[i].getAccNo())) {
                temp = listOfAcc[i];
                break;
            }else i++;
        }

        return temp;
    }
}
