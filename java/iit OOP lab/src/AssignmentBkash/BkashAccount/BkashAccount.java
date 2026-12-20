package AssignmentBkash.BkashAccount;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BkashAccount {
    public static double SEND_MONEY_FEE = 5.0;
    public static double SEND_MONEY_FREE_LIMIT = 500.0;
    public static double CASH_OUT_FEE_RATE = 0.0185;
    public static double MIN_RECHARGE = 20.0;
    public static double MAX_RECHARGE = 1000.0;
    public static double MAX_CASH_IN = 25000.0;

    private static Random RANDOM = new Random();

    private String mobileNumber;
    private  String accountHolderName;
    private double balance;
    private String pin;
    private  List<TransactionRecord> transactionHistory;

    public BkashAccount(String mobileNumber, String accountHolderName, double initialBalance, String pin) {
        if (!isValidMobileNumber(mobileNumber)) {
            throw new IllegalArgumentException("Invalid mobile number. Must be 11 digits starting with 01.");
        }
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be empty.");
        }
        if (!isValidPin(pin)) {
            throw new IllegalArgumentException("Invalid PIN. Must be exactly 5 digits.");
        }
        this.mobileNumber = mobileNumber.trim();
        this.accountHolderName = accountHolderName.trim();
        this.balance = initialBalance >= 0 ? roundToTwoDecimals(initialBalance) : 0.0;
        this.pin = pin;
        this.transactionHistory = new ArrayList<>();
    }


    public static boolean isValidMobileNumber(String number) {
        return number != null && number.trim().matches("^01\\d{9}$");
    }

    public static boolean isValidPin(String pin) {
        return pin != null && pin.matches("^\\d{5}$");
    }

    public static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static double calculateSendMoneyFee(double amount) {
        double cleanAmount = roundToTwoDecimals(amount);
        return cleanAmount > SEND_MONEY_FREE_LIMIT ? SEND_MONEY_FEE : 0.0;
    }

    public static double calculateCashOutFee(double amount) {
        double cleanAmount = roundToTwoDecimals(amount);
        return roundToTwoDecimals(cleanAmount * CASH_OUT_FEE_RATE);
    }

    private static String generateTrxId() {
        return "TRX" + (100000 + RANDOM.nextInt(900000));
    }

    private void addLog(String trxId, String type, double amount, double fee, boolean credit, String counterparty) {
        transactionHistory.add(new TransactionRecord(trxId, type, amount, fee, credit, counterparty));
    }


    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public boolean verifyPin(String inputPin) {
        return inputPin != null && this.pin.equals(inputPin);
    }


    public boolean sendMoney(BkashAccount receiver, double amount, String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN. Transaction cancelled.");
            return false;
        }
        if (receiver == null || this.mobileNumber.equals(receiver.mobileNumber)) {
            System.out.println("Error: Invalid receiver account.");
            return false;
        }

        double cleanAmount = roundToTwoDecimals(amount);
        if (cleanAmount <= 0) {
            System.out.println("Error: Amount must be at least 0.01 Tk.");
            return false;
        }

        double fee = calculateSendMoneyFee(cleanAmount);
        double totalDeduction = roundToTwoDecimals(cleanAmount + fee);

        if (totalDeduction > this.balance) {
            System.out.printf("Error: Insufficient balance. Needed: %.2f Tk (incl. %.2f Tk fee), Available: %.2f Tk%n",
                    totalDeduction, fee, this.balance);
            return false;
        }

        String trxId = generateTrxId();
        this.balance = roundToTwoDecimals(this.balance - totalDeduction);
        receiver.balance = roundToTwoDecimals(receiver.balance + cleanAmount);

        this.addLog(trxId, "Send Money", cleanAmount, fee, false, "To: " + receiver.mobileNumber);
        receiver.addLog(trxId, "Received Money", cleanAmount, 0.0, true, "From: " + this.mobileNumber);

        System.out.println("\n--- Send Money Successful ---");
        System.out.printf("TrxID      : %s%n", trxId);
        System.out.printf("To         : %s (%s)%n", receiver.accountHolderName, receiver.mobileNumber);
        System.out.printf("Amount     : %.2f Tk%n", cleanAmount);
        System.out.printf("Fee        : %.2f Tk%n", fee);
        System.out.printf("New Balance: %.2f Tk%n", this.balance);
        System.out.println("-----------------------------");
        return true;
    }

    public boolean mobileRecharge(String operator, String targetNumber, double amount, String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN. Recharge cancelled.");
            return false;
        }
        if (!isValidMobileNumber(targetNumber)) {
            System.out.println("Error: Invalid mobile number. Must be 11 digits starting with 01.");
            return false;
        }

        double cleanAmount = roundToTwoDecimals(amount);
        if (cleanAmount < MIN_RECHARGE || cleanAmount > MAX_RECHARGE) {
            System.out.printf("Error: Recharge amount must be between %.0f Tk and %.0f Tk.%n",
                    MIN_RECHARGE, MAX_RECHARGE);
            return false;
        }
        if (cleanAmount > this.balance) {
            System.out.printf("Error: Insufficient balance. Available: %.2f Tk%n", this.balance);
            return false;
        }

        String trxId = generateTrxId();
        this.balance = roundToTwoDecimals(this.balance - cleanAmount);
        this.addLog(trxId, "Mobile Recharge", cleanAmount, 0.0, false, operator + " (" + targetNumber.trim() + ")");

        System.out.println("\n--- Mobile Recharge Successful ---");
        System.out.printf("TrxID      : %s%n", trxId);
        System.out.printf("Operator   : %s%n", operator);
        System.out.printf("Number     : %s%n", targetNumber.trim());
        System.out.printf("Amount     : %.2f Tk%n", cleanAmount);
        System.out.printf("New Balance: %.2f Tk%n", this.balance);
        System.out.println("--------------------------------");
        return true;
    }

    public boolean cashOut(String agentNumber, double amount, String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN. Cash Out cancelled.");
            return false;
        }
        if (!isValidMobileNumber(agentNumber)) {
            System.out.println("Error: Invalid agent number. Must be 11 digits starting with 01.");
            return false;
        }

        double cleanAmount = roundToTwoDecimals(amount);
        if (cleanAmount <= 0) {
            System.out.println("Error: Amount must be at least 0.01 Tk.");
            return false;
        }

        double fee = calculateCashOutFee(cleanAmount);
        double totalDeduction = roundToTwoDecimals(cleanAmount + fee);

        if (totalDeduction > this.balance) {
            System.out.printf("Error: Insufficient balance. Needed: %.2f Tk (incl. %.2f Tk fee), Available: %.2f Tk%n",
                    totalDeduction, fee, this.balance);
            return false;
        }

        String trxId = generateTrxId();
        this.balance = roundToTwoDecimals(this.balance - totalDeduction);
        this.addLog(trxId, "Cash Out", cleanAmount, fee, false, "Agent: " + agentNumber.trim());

        System.out.println("\n--- Cash Out Successful ---");
        System.out.printf("TrxID        : %s%n", trxId);
        System.out.printf("Agent        : %s%n", agentNumber.trim());
        System.out.printf("Amount       : %.2f Tk%n", cleanAmount);
        System.out.printf("Fee (1.85%%)  : %.2f Tk%n", fee);
        System.out.printf("Total Deduct : %.2f Tk%n", totalDeduction);
        System.out.printf("New Balance  : %.2f Tk%n", this.balance);
        System.out.println("---------------------------");
        return true;
    }

    public boolean cashIn(double amount, String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN. Cash In cancelled.");
            return false;
        }

        double cleanAmount = roundToTwoDecimals(amount);
        if (cleanAmount <= 0 || cleanAmount > MAX_CASH_IN) {
            System.out.printf("Error: Cash In amount must be at least 0.01 Tk and at most %.0f Tk.%n", MAX_CASH_IN);
            return false;
        }

        String trxId = generateTrxId();
        this.balance = roundToTwoDecimals(this.balance + cleanAmount);
        this.addLog(trxId, "Cash In", cleanAmount, 0.0, true, "Self / Agent");

        System.out.println("\n--- Cash In Successful ---");
        System.out.printf("TrxID      : %s%n", trxId);
        System.out.printf("Amount     : %.2f Tk%n", cleanAmount);
        System.out.printf("New Balance: %.2f Tk%n", this.balance);
        System.out.println("--------------------------");
        return true;
    }


    public void checkBalance(String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN.");
            return;
        }
        System.out.printf("%nYour current bKash balance is: %.2f Tk%n", this.balance);
    }

    public void printMiniStatement(String inputPin) {
        if (!verifyPin(inputPin)) {
            System.out.println("Error: Wrong PIN.");
            return;
        }
        System.out.println("\n====================== MINI STATEMENT ======================");
        System.out.printf("Account: %s (%s)%n", this.accountHolderName, this.mobileNumber);
        System.out.println("------------------------------------------------------------");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found yet.");
        } else {
            // Print newest transactions first
            for (int i = transactionHistory.size() - 1; i >= 0; i--) {
                System.out.println(transactionHistory.get(i));
            }
        }
        System.out.println("============================================================");
    }

    public boolean changePin(String oldPin, String newPin) {
        if (!verifyPin(oldPin)) {
            System.out.println("Error: Current PIN is incorrect.");
            return false;
        }
        if (!isValidPin(newPin)) {
            System.out.println("Error: New PIN must be exactly 5 digits.");
            return false;
        }
        if (this.pin.equals(newPin)) {
            System.out.println("Error: New PIN cannot be the same as the old PIN.");
            return false;
        }
        this.pin = newPin;
        System.out.println("Success: Your bKash PIN has been updated.");
        return true;
    }
}
