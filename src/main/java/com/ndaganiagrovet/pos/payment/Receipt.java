package com.ndaganiagrovet.pos.payment;

import com.ndaganiagrovet.pos.model.PaymentMethod;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable receipt generated after a payment is processed.
 */
public final class Receipt {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PaymentMethod paymentMethod;
    private final double amountDue;
    private final double amountPaid;
    private final double changeDue;
    private final String transactionCode;
    private final LocalDateTime timestamp;

    public Receipt(PaymentMethod paymentMethod, double amountDue, double amountPaid,
                   double changeDue, String transactionCode, LocalDateTime timestamp) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method must not be null.");
        }
        this.paymentMethod = paymentMethod;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.changeDue = changeDue;
        this.transactionCode = transactionCode == null ? "" : transactionCode;
        this.timestamp = timestamp == null ? LocalDateTime.now() : timestamp;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public double getChangeDue() {
        return changeDue;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns a formatted summary of the receipt suitable for display.
     *
     * @return formatted receipt text
     */
    public String formatSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Ndagani Agrovet Receipt\n");
        sb.append("Date: ").append(timestamp.format(TIME_FORMAT)).append("\n");
        sb.append("Method: ").append(paymentMethod).append("\n");
        sb.append(String.format("Total Due: KES %,.2f%n", amountDue));
        sb.append(String.format("Amount Paid: KES %,.2f%n", amountPaid));
        if (paymentMethod == PaymentMethod.CASH) {
            sb.append(String.format("Change Due: KES %,.2f%n", changeDue));
        } else {
            sb.append("M-Pesa Code: ").append(transactionCode).append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Receipt{"
                + "paymentMethod=" + paymentMethod
                + ", amountDue=" + amountDue
                + ", amountPaid=" + amountPaid
                + ", changeDue=" + changeDue
                + ", transactionCode='" + transactionCode + '\''
                + ", timestamp=" + timestamp
                + '}';
    }
}
