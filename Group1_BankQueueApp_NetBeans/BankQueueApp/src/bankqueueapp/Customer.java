package bankqueueapp;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a customer in the bank queue
 */
public class Customer {
    private static int counter = 1;

    private int ticketNumber;
    private String name;
    private String transactionType;
    private LocalTime arrivalTime;
    private LocalTime serviceStartTime;
    private LocalTime serviceEndTime;
    private int priority; // 1=Senior/PWD, 2=Regular

    public static final String[] TRANSACTION_TYPES = {
        "Cash Deposit",
        "Cash Withdrawal",
        "Fund Transfer",
        "Loan Payment",
        "Account Opening",
        "Balance Inquiry",
        "Bill Payment",
        "Check Encashment"
    };

    public Customer(String name, String transactionType, boolean isSeniorOrPWD) {
        this.ticketNumber = counter++;
        this.name = name;
        this.transactionType = transactionType;
        this.arrivalTime = LocalTime.now();
        this.priority = isSeniorOrPWD ? 1 : 2;
    }

    public static void resetCounter() {
        counter = 1;
    }

    // --- Getters & Setters ---
    public int getTicketNumber() { return ticketNumber; }
    public String getName() { return name; }
    public String getTransactionType() { return transactionType; }
    public int getPriority() { return priority; }
    public String getPriorityLabel() { return priority == 1 ? "Priority (Senior/PWD)" : "Regular"; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public LocalTime getServiceStartTime() { return serviceStartTime; }
    public LocalTime getServiceEndTime() { return serviceEndTime; }

    public void setServiceStartTime(LocalTime t) { this.serviceStartTime = t; }
    public void setServiceEndTime(LocalTime t) { this.serviceEndTime = t; }

    public String getFormattedArrival() {
        return arrivalTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
    }
    public String getFormattedStart() {
        return serviceStartTime != null ? serviceStartTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a")) : "--";
    }
    public String getFormattedEnd() {
        return serviceEndTime != null ? serviceEndTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a")) : "--";
    }

    public long getWaitingSeconds() {
        if (serviceStartTime == null) return 0;
        return java.time.Duration.between(arrivalTime, serviceStartTime).getSeconds();
    }

    public long getServiceSeconds() {
        if (serviceStartTime == null || serviceEndTime == null) return 0;
        return java.time.Duration.between(serviceStartTime, serviceEndTime).getSeconds();
    }

    public String getTicketDisplay() {
        return String.format("%s-%04d", priority == 1 ? "P" : "A", ticketNumber);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Arrived: %s",
            getTicketDisplay(), name, transactionType, getFormattedArrival());
    }
}
