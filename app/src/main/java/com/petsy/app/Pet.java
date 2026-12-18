package com.petsy.app;

public class Pet {
    public long id;
    public String name;
    public String category;
    public int ageMonths;
    public String gender;
    public double price;
    public boolean vaccinated;
    public boolean sold;
    public byte[] photo; // small JPEG, null if none
    public long reservedFor; // customer id holding a reservation, 0 if none
    public String notes;

    public String getAgeText() {
        if (ageMonths < 12) {
            return ageMonths + (ageMonths == 1 ? " month" : " months");
        }
        int years = ageMonths / 12;
        int rem = ageMonths % 12;
        String text = years + (years == 1 ? " year" : " years");
        return rem > 0 ? text + " " + rem + " mo" : text;
    }
}
