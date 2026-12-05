package com.ndaganiagrovet.pos.payment;

import com.ndaganiagrovet.pos.model.PaymentMethod;
import java.time.LocalDateTime;

/**
 * Processes M-Pesa payments and validates that the transaction code is exactly 10 characters.
 */
public class MpesaPayment extends Payment {

    private static final int REQUIRED_CODE_LENGTH = 10;

    private final String transactionCode;

    /**
     * Creates an M-Pesa payment with a 10-character transaction code.
     *
     * @param transactionCode the M-Pesa confirmation code
     */
    public MpesaPayment(String transactionCode) {
        String normalized = transactionCode == null ? "" : transactionCode.trim().toUpperCase();
        if (normalized.length() != REQUIRED_CODE_LENGTH || !normalized.matches("[A-Z0-9]{10}")) {
            throw new IllegalArgumentException(
                    "M-Pesa transaction code must be exactly 10 alphanumeric characters.");
        }
        this.transactionCode = normalized;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    @Override
    public Receipt process(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        return new Receipt(PaymentMethod.MPESA, amount, amount, 0.0, transactionCode, LocalDateTime.now());
    }
}
