package com.ndaganiagrovet.pos.payment;

import com.ndaganiagrovet.pos.model.PaymentMethod;
import java.time.LocalDateTime;

/**
 * Processes cash payments and computes the change due to the customer.
 */
public class CashPayment extends Payment {

    private final double amountTendered;

    /**
     * Creates a cash payment with the amount handed over by the customer.
     *
     * @param amountTendered cash tendered in KES
     */
    public CashPayment(double amountTendered) {
        if (amountTendered <= 0) {
            throw new IllegalArgumentException("Cash tendered must be greater than zero.");
        }
        this.amountTendered = amountTendered;
    }

    public double getAmountTendered() {
        return amountTendered;
    }

    @Override
    public Receipt process(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (amountTendered < amount) {
            throw new IllegalArgumentException(
                    String.format("Insufficient cash tendered. Due: KES %,.2f, Tendered: KES %,.2f",
                            amount, amountTendered));
        }
        double changeDue = Math.round((amountTendered - amount) * 100.0) / 100.0;
        return new Receipt(PaymentMethod.CASH, amount, amountTendered, changeDue, "", LocalDateTime.now());
    }
}
