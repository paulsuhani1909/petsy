package com.petsy.app;

public class Appointment {
    public long id;
    public long customerId;
    public String customerName;
    public String type;
    public long scheduledAt;
    public String notes;
    public String status; // Requested, Confirmed, Completed, Cancelled
}
