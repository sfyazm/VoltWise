package com.ainin.voltwise;

/**
 * Bill
 * ----
 * A simple "box" that holds ONE saved bill record.
 * Each Bill object = one row in the database table.
 *
 * Table row:  id | month | units | rebate | total_charges | final_cost
 */
public class Bill {

    private int id;              // unique number given by the database
    private String month;        // e.g. "January"
    private int units;           // kWh used, 1 - 1000
    private double rebate;       // rebate percent, 0 - 5
    private double totalCharges; // cost before rebate (RM)
    private double finalCost;    // cost after rebate (RM)

    /** Use this when creating a NEW bill (the database will give it an id later). */
    public Bill(String month, int units, double rebate, double totalCharges, double finalCost) {
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    /** Use this when reading an EXISTING bill from the database (it already has an id). */
    public Bill(int id, String month, int units, double rebate, double totalCharges, double finalCost) {
        this(month, units, rebate, totalCharges, finalCost);
        this.id = id;
    }

    // ----- Getters (read a value) -----
    public int getId() { return id; }
    public String getMonth() { return month; }
    public int getUnits() { return units; }
    public double getRebate() { return rebate; }
    public double getTotalCharges() { return totalCharges; }
    public double getFinalCost() { return finalCost; }

    // ----- Setters (change a value, used when editing) -----
    public void setMonth(String month) { this.month = month; }
    public void setUnits(int units) { this.units = units; }
    public void setRebate(double rebate) { this.rebate = rebate; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}
