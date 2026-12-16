package com.petsy.app;

public class Reservation {
    public long id;
    public long petId;
    public String petName;
    public long customerId;
    public String customerName;
    public String status; // Pending, Approved, Rejected, Cancelled, Completed
    public long createdAt;
}
