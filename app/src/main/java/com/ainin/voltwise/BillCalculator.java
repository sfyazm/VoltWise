package com.ainin.voltwise;

import java.util.Locale;

/**
 * BillCalculator
 * --------------
 * Think of this class as the "calculator brain" of the app.
 * It does NOT touch the screen or the database. It only does maths.
 * Keeping the maths here (instead of inside MainActivity) means
 * MainActivity and DetailActivity can both reuse the same formula.
 *
 * How block tariff works (like a staircase):
 *   - The first 200 kWh are charged at the cheapest step (21.8 sen).
 *   - The next 100 kWh (201 - 300) go up one step (33.4 sen).
 *   - The next 300 kWh (301 - 600) go up again (51.6 sen).
 *   - Everything after 600 kWh is the top step (54.6 sen).
 * We "fill" each step one by one until we run out of units.
 */
public class BillCalculator {

    // Size of each block in kWh. The last block is "onwards", so we use a huge number.
    private static final int[] BLOCK_SIZES = {200, 100, 300, Integer.MAX_VALUE};

    // Rate of each block in RM per kWh (21.8 sen = RM 0.218).
    private static final double[] RATES = {0.218, 0.334, 0.516, 0.546};

    // Input limits given in the assignment brief.
    public static final int MIN_UNITS = 1;
    public static final int MAX_UNITS = 1000;

    /**
     * Works out the total charges (before rebate) for the given units.
     * Example: 250 kWh -> (200 x 0.218) + (50 x 0.334) = RM 60.30
     */
    public static double calculateTotalCharges(int units) {
        double total = 0;
        int remaining = units; // units that still need to be charged

        // Go through each block, from cheapest to most expensive
        for (int i = 0; i < BLOCK_SIZES.length && remaining > 0; i++) {
            // Take as many units as this block can hold (or whatever is left)
            int unitsInThisBlock = Math.min(remaining, BLOCK_SIZES[i]);
            total += unitsInThisBlock * RATES[i];
            remaining -= unitsInThisBlock;
        }
        return total;
    }

    /**
     * Final cost = Total charges - (Total charges x rebate%)
     * Example: RM 32.70 with 5% rebate -> 32.70 - (32.70 x 0.05) = RM 31.07
     *
     * @param rebatePercent a number like 5 for 5% (NOT 0.05)
     */
    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * (rebatePercent / 100.0));
    }

    /**
     * Builds a friendly text showing how the total was calculated, block by block.
     * This is shown under the result so the user understands the number.
     */
    public static String getBreakdown(int units) {
        StringBuilder text = new StringBuilder();
        int remaining = units;

        for (int i = 0; i < BLOCK_SIZES.length && remaining > 0; i++) {
            int unitsInThisBlock = Math.min(remaining, BLOCK_SIZES[i]);
            double cost = unitsInThisBlock * RATES[i];
            text.append(String.format(Locale.US,
                    "Block %d: %d kWh x RM %.3f = RM %.2f\n",
                    i + 1, unitsInThisBlock, RATES[i], cost));
            remaining -= unitsInThisBlock;
        }
        return text.toString().trim(); // trim removes the last extra new line
    }

    /**
     * Checks the "units" text typed by the user.
     *
     * @return null if the input is OK, or an error message to show the user.
     */
    public static String validateUnits(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Please enter the units used (1 - 1000 kWh).";
        }
        int units;
        try {
            units = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            // Happens if the text is not a whole number
            return "Please enter a whole number only.";
        }
        if (units < MIN_UNITS || units > MAX_UNITS) {
            return "Units must be between 1 and 1000 kWh.";
        }
        return null; // null means "no error"
    }

    /** Turns 60.3 into "RM 60.30" so money always shows 2 decimal places. */
    public static String formatRM(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }

    /** Turns 5.0 into "5%". */
    public static String formatPercent(double percent) {
        return String.format(Locale.US, "%.0f%%", percent);
    }
}
