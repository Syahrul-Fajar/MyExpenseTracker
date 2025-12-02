package com.C2C023113.myexpensetracker;

public class Expense {
    private String name;
    private double nominal;
    private String category;
    private String date;

    public Expense(String name, double nominal, String category, String date) {
        this.name = name;
        this.nominal = nominal;
        this.category = category;
        this.date = date;
    }

    // Getter dan Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getNominal() { return nominal; }
    public void setNominal(double nominal) { this.nominal = nominal; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}