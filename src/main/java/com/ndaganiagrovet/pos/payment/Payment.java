package com.ndaganiagrovet.pos.payment;

/**
 * Abstract base class for point-of-sale payment processors.
 */
public abstract class Payment {

    /**
     * Processes a payment for the given total amount and returns an immutable Receipt.
     *
     * @param amount total amount due in KES
     * @return immutable Receipt describing the completed payment
     */
    public abstract Receipt process(double amount);
}
