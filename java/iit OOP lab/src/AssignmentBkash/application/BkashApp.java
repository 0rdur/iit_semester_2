package AssignmentBkash.application;
import AssignmentBkash.BkashAccount.BkashAccount;
import java.util.ArrayList;
import java.util.Scanner;

public class BkashApp {
    private static final Scanner SC = new Scanner(System.in);
    private static final ArrayList<BkashAccount> ACCOUNTS = new ArrayList<>();
    private static final double WELCOME_BONUS = 50.0;

    public static void main(String[] args) {
        seedDummyAccounts();

        while (true) {
            System.out.println("\n========== WELCOME TO bKash ==========");
            System.out.println("1. Login");
            System.out.println("2. Register New Account");
            System.out.println("0. Exit");
            System.out.println("======================================");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    handleRegister();
                    break;
                case 0:
                    System.out.println("Thank you for using bKash. Goodbye!");
                    SC.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 0, 1, or 2.");
                    break;
            }
        }
    }

    private static void seedDummyAccounts() {
        ACCOUNTS.add(new BkashAccount("01711000001", "Maryam Saeed", 10000.0, "12345"));
        ACCOUNTS.add(new BkashAccount("01711000002", "Khaled Rahman", 50000.0, "54321"));
        ACCOUNTS.add(new BkashAccount("01811000003", "Sadia Islam", 2500.0, "01234"));
    }


    private static void handleLogin() {
        String mobile = readLine("Enter 11-digit mobile number: ");
        BkashAccount account = findAccount(mobile);

        if (account == null) {
            System.out.println("Account not found. Please check the number or register first.");
            return;
        }

        String pin = readLine("Enter 5-digit PIN: ");
        if (!account.verifyPin(pin)) {
            System.out.println("Wrong PIN. Login failed.");
            return;
        }

        System.out.println("\nWelcome back, " + account.getAccountHolderName() + "!");
        showMainMenu(account);
    }

    private static void handleRegister() {
        System.out.println("\n--- Register New bKash Account ---");
        String name = readLine("Enter full name: ");
        if (name.trim().isEmpty()) {
            System.out.println("Error: Name cannot be empty.");
            return;
        }

        String mobile = readLine("Enter 11-digit mobile number (starts with 01): ");
        if (!BkashAccount.isValidMobileNumber(mobile)) {
            System.out.println("Error: Invalid mobile number. Must be 11 digits starting with 01.");
            return;
        }
        if (findAccount(mobile) != null) {
            System.out.println("Error: An account with this mobile number already exists.");
            return;
        }

        String pin = readLine("Set a 5-digit PIN: ");
        if (!BkashAccount.isValidPin(pin)) {
            System.out.println("Error: PIN must be exactly 5 digits.");
            return;
        }

        String confirmPin = readLine("Confirm 5-digit PIN: ");
        if (!pin.equals(confirmPin)) {
            System.out.println("Error: PINs do not match. Registration cancelled.");
            return;
        }

        BkashAccount newAccount = new BkashAccount(mobile, name, WELCOME_BONUS, pin);
        ACCOUNTS.add(newAccount);
        System.out.printf("Success! Account created for %s (%s). Welcome bonus: %.2f Tk.%n",
                newAccount.getAccountHolderName(), newAccount.getMobileNumber(), WELCOME_BONUS);
    }


    private static void showMainMenu(BkashAccount current) {
        while (true) {
            System.out.println("\n========== bKash (*247#) ==========");
            System.out.printf("User: %s (%s)%n", current.getAccountHolderName(), current.getMobileNumber());
            System.out.println("1. Send Money");
            System.out.println("2. Mobile Recharge");
            System.out.println("3. Cash Out");
            System.out.println("4. Cash In");
            System.out.println("5. My bKash");
            System.out.println("0. Logout");
            System.out.println("===================================");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    handleSendMoney(current);
                    break;
                case 2:
                    handleMobileRecharge(current);
                    break;
                case 3:
                    handleCashOut(current);
                    break;
                case 4:
                    handleCashIn(current);
                    break;
                case 5:
                    bkashMenu(current);
                    break;
                case 0:
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }

    private static void handleSendMoney(BkashAccount current) {
        System.out.println("\n--- Send Money ---");
        String receiverMobile = readLine("Enter receiver 11-digit mobile number: ");

        if (!BkashAccount.isValidMobileNumber(receiverMobile)) {
            System.out.println("Error: Invalid mobile number.");
            return;
        }
        if (receiverMobile.equals(current.getMobileNumber())) {
            System.out.println("Error: You cannot send money to your own account.");
            return;
        }

        BkashAccount receiver = findAccount(receiverMobile);
        if (receiver == null) {
            System.out.println("Error: Receiver bKash account not found.");
            return;
        }

        double amount = BkashAccount.roundToTwoDecimals(readDouble("Enter amount (Tk): "));
        if (amount <= 0) {
            System.out.println("Error: Amount must be at least 0.01 Tk.");
            return;
        }

        double fee = BkashAccount.calculateSendMoneyFee(amount);
        double total = BkashAccount.roundToTwoDecimals(amount + fee);
        System.out.printf("%nSummary -> To: %s (%s) | Amount: %.2f Tk | Fee: %.2f Tk | Total: %.2f Tk%n",
                receiver.getAccountHolderName(), receiver.getMobileNumber(), amount, fee, total);

        String pin = readLine("Enter 5-digit PIN to confirm: ");
        current.sendMoney(receiver, amount, pin);
    }

    private static void handleMobileRecharge(BkashAccount current) {
        System.out.println("\n--- Mobile Recharge ---");
        System.out.println("Select Operator:");
        System.out.println("1. GP");
        System.out.println("2. Robi");
        System.out.println("3. Banglalink");
        System.out.println("4. Airtel");
        System.out.println("5. Teletalk");
        System.out.println("0. Cancel");
        int opChoice = readInt("Enter operator choice: ");

        String operator;
        switch (opChoice) {
            case 1:
                operator = "GP";
                break;
            case 2:
                operator = "Robi";
                break;
            case 3:
                operator = "Banglalink";
                break;
            case 4:
                operator = "Airtel";
                break;
            case 5:
                operator = "Teletalk";
                break;
            case 0:
                System.out.println("Recharge cancelled.");
                return;
            default:
                System.out.println("Error: Invalid operator choice.");
                return;
        }

        String targetNumber = readLine("Enter 11-digit mobile number: ");
        if (!BkashAccount.isValidMobileNumber(targetNumber)) {
            System.out.println("Error: Invalid mobile number. Must be 11 digits starting with 01.");
            return;
        }

        double amount = BkashAccount.roundToTwoDecimals(readDouble(String.format("Enter amount (%.0f - %.0f Tk): ",
                BkashAccount.MIN_RECHARGE, BkashAccount.MAX_RECHARGE)));
        if (amount < BkashAccount.MIN_RECHARGE || amount > BkashAccount.MAX_RECHARGE) {
            System.out.printf("Error: Recharge amount must be between %.0f Tk and %.0f Tk.%n",
                    BkashAccount.MIN_RECHARGE, BkashAccount.MAX_RECHARGE);
            return;
        }

        String pin = readLine("Enter 5-digit PIN to confirm: ");
        current.mobileRecharge(operator, targetNumber, amount, pin);
    }

    private static void handleCashOut(BkashAccount current) {
        System.out.println("\n--- Cash Out ---");
        String agentNumber = readLine("Enter Agent 11-digit mobile number: ");
        if (!BkashAccount.isValidMobileNumber(agentNumber)) {
            System.out.println("Error: Invalid agent number. Must be 11 digits starting with 01.");
            return;
        }

        double amount = BkashAccount.roundToTwoDecimals(readDouble("Enter amount (Tk): "));
        if (amount <= 0) {
            System.out.println("Error: Amount must be at least 0.01 Tk.");
            return;
        }

        double fee = BkashAccount.calculateCashOutFee(amount);
        double total = BkashAccount.roundToTwoDecimals(amount + fee);
        System.out.printf("%nSummary -> Agent: %s | Amount: %.2f Tk | Fee (1.85%%): %.2f Tk | Total Deduct: %.2f Tk%n",
                agentNumber, amount, fee, total);

        String pin = readLine("Enter 5-digit PIN to confirm: ");
        current.cashOut(agentNumber, amount, pin);
    }

    private static void handleCashIn(BkashAccount current) {
        System.out.println("\n--- Cash In ---");
        double amount = BkashAccount.roundToTwoDecimals(
                readDouble(String.format("Enter amount (max %.0f Tk): ", BkashAccount.MAX_CASH_IN)));
        if (amount <= 0 || amount > BkashAccount.MAX_CASH_IN) {
            System.out.printf("Error: Cash In amount must be at least 0.01 Tk and at most %.0f Tk.%n",
                    BkashAccount.MAX_CASH_IN);
            return;
        }

        String pin = readLine("Enter 5-digit PIN to confirm: ");
        current.cashIn(amount, pin);
    }


    private static void bkashMenu(BkashAccount current) {
        while (true) {
            System.out.println("\n========== MY bKash ==========");
            System.out.println("1. Check Balance");
            System.out.println("2. Mini Statement");
            System.out.println("3. Change PIN");
            System.out.println("0. Back to Main Menu");
            System.out.println("==============================");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: {
                    String pin = readLine("Enter 5-digit PIN: ");
                    current.checkBalance(pin);
                    break;
                }
                case 2: {
                    String pin = readLine("Enter 5-digit PIN: ");
                    current.printMiniStatement(pin);
                    break;
                }
                case 3: {
                    String oldPin = readLine("Enter current 5-digit PIN: ");
                    String newPin = readLine("Enter new 5-digit PIN: ");
                    String confirmPin = readLine("Confirm new 5-digit PIN: ");
                    if (!newPin.equals(confirmPin)) {
                        System.out.println("Error: New PINs do not match.");
                    } else {
                        current.changePin(oldPin, newPin);
                    }
                    break;
                }
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }
    }


    private static BkashAccount findAccount(String mobileNumber) {
        if (mobileNumber == null) {
            return null;
        }
        String cleaned = mobileNumber.trim();
        for (BkashAccount acc : ACCOUNTS) {
            if (acc.getMobileNumber().equals(cleaned)) {
                return acc;
            }
        }
        return null;
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                double val = Double.parseDouble(input);
                if (Double.isNaN(val) || Double.isInfinite(val)) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
