package AssignmentBkash.BkashAccount;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionRecord {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private String trxId;
    private String type;
    private double amount;
    private double fee;
    private boolean credit;
    private String counterparty;
    private LocalDateTime timestamp;

    public TransactionRecord(String trxId, String type, double amount, double fee, boolean credit, String counterparty) {
        this.trxId = trxId;
        this.type = type;
        this.amount = amount;
        this.fee = fee;
        this.credit = credit;
        this.counterparty = counterparty;
        this.timestamp = LocalDateTime.now();
    }

    public String getTrxId() {
        return trxId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getFee() {
        return fee;
    }

    public boolean isCredit() {
        return credit;
    }

    public String getCounterparty() {
        return counterparty;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        String sign = credit ? "+" : "-";
        return String.format("%s | %s | %-15s | %s%.2f Tk (Fee: %.2f Tk) | %s",
                trxId,
                timestamp.format(FORMATTER),
                type,
                sign,
                amount,
                fee,
                counterparty);
    }
}
