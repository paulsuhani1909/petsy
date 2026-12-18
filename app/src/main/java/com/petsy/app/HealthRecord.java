package com.petsy.app;

public class HealthRecord {
    public long id;
    public long petId;
    public String type; // Vaccination, Medication, Check-up
    public String title;
    public long date;
    public long nextDue; // 0 means no follow-up
    public String notes;
}
