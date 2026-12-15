package com.petsy.app;

public class Sale {
    public long id;
    public long customerId; // 0 means walk-in customer
    public String customerName;
    public long createdAt;
    public double subtotal;
    public double discountPct;
    public double gstPct;
    public double total;
    public String payment;

    public double discountAmount() {
        return subtotal * discountPct / 100.0;
    }

    public double gstAmount() {
        return (subtotal - discountAmount()) * gstPct / 100.0;
    }

    /** Sets the money fields: total = subtotal - discount + GST on the discounted amount. */
    public void calculate(double subtotal, double discountPct, double gstPct) {
        this.subtotal = subtotal;
        this.discountPct = discountPct;
        this.gstPct = gstPct;
        this.total = subtotal - discountAmount() + gstAmount();
    }
}
