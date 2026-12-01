package com.ainin.voltwise;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * MainActivity (the home screen)
 * ------------------------------
 * Flow of this screen:
 *   1. User picks a month (Spinner = dropdown)
 *   2. User types units used (EditText, numbers only)
 *   3. User slides the rebate (SeekBar = slider, 0 - 5%)
 *   4. CALCULATE  -> result shows on the SAME page
 *   5. SAVE       -> result stored in the SQLite database
 * The top bar has History and About buttons.
 */
public class MainActivity extends AppCompatActivity {

    // ----- Views on the screen -----
    private ScrollView scrollMain;
    private Spinner spinnerMonth;
    private TextInputLayout layoutUnits;
    private TextInputEditText editUnits;
    private SeekBar seekRebate;
    private TextView textRebateValue;
    private MaterialCardView cardResult;
    private TextView textTotalCharges;
    private TextView textFinalCost;
    private TextView textBreakdown;

    // ----- Database -----
    private DatabaseHelper dbHelper;

    // ----- The latest calculated values (used when saving) -----
    private String currentMonth;
    private int currentUnits;
    private double currentRebate;
    private double currentTotal;
    private double currentFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Step 1: connect Java variables to the views in activity_main.xml
        scrollMain = findViewById(R.id.scrollMain);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        layoutUnits = findViewById(R.id.layoutUnits);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        cardResult = findViewById(R.id.cardResult);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        textBreakdown = findViewById(R.id.textBreakdown);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnSave = findViewById(R.id.btnSave);

        // Step 2: fill the month dropdown using the list in strings.xml
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Step 3: update the "0%" label live while the slider moves
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateValue.setText(BillCalculator.formatPercent(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // Step 4: what each button does
        btnCalculate.setOnClickListener(v -> calculateAndShow());
        btnSave.setOnClickListener(v -> saveRecord());
        btnClear.setOnClickListener(v -> clearForm());
    }

    /**
     * Checks all inputs. Shows an error message on the wrong field.
     * @return true if everything is OK
     */
    private boolean validateInputs() {
        boolean isValid = true;

        // Check the month (position 0 is "-- Select month --")
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            View selected = spinnerMonth.getSelectedView();
            if (selected instanceof TextView) {
                // Shows a red "!" icon on the dropdown
                ((TextView) selected).setError(getString(R.string.error_month));
            }
            Toast.makeText(this, R.string.error_month, Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Check the units using the shared rule in BillCalculator
        String unitsError = BillCalculator.validateUnits(getUnitsText());
        layoutUnits.setError(unitsError); // null removes the error
        if (unitsError != null) {
            if (isValid) {
                editUnits.requestFocus(); // move the cursor to the wrong field
            }
            isValid = false;
        }
        return isValid;
    }

    /**
     * Validates, calculates, and shows the result on this same page.
     * @return true if the calculation worked
     */
    private boolean calculateAndShow() {
        if (!validateInputs()) {
            return false;
        }

        // Read the inputs
        currentMonth = spinnerMonth.getSelectedItem().toString();
        currentUnits = Integer.parseInt(getUnitsText());
        currentRebate = seekRebate.getProgress();

        // Do the maths
        currentTotal = BillCalculator.calculateTotalCharges(currentUnits);
        currentFinal = BillCalculator.calculateFinalCost(currentTotal, currentRebate);

        // Show the outputs (formatted as RM 0.00)
        textTotalCharges.setText(BillCalculator.formatRM(currentTotal));
        textFinalCost.setText(BillCalculator.formatRM(currentFinal));
        textBreakdown.setText(BillCalculator.getBreakdown(currentUnits)
                + "\nRebate " + BillCalculator.formatPercent(currentRebate)
                + ": - " + BillCalculator.formatRM(currentTotal - currentFinal));

        cardResult.setVisibility(View.VISIBLE);
        hideKeyboard();

        // Scroll down so the user can see the result card
        scrollMain.post(() -> scrollMain.smoothScrollTo(0, cardResult.getTop()));
        return true;
    }

    /** Calculates again (to be safe) then saves the record into SQLite. */
    private void saveRecord() {
        if (!calculateAndShow()) {
            return;
        }

        Bill bill = new Bill(currentMonth, currentUnits, currentRebate, currentTotal, currentFinal);
        long newId = dbHelper.insertBill(bill);

        if (newId == -1) {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
        } else {
            // Snackbar = message bar at the bottom with a VIEW shortcut
            Snackbar.make(findViewById(android.R.id.content),
                            getString(R.string.msg_saved, currentMonth), Snackbar.LENGTH_LONG)
                    .setAction(R.string.action_view, v -> openHistory())
                    .show();
        }
    }

    /** Resets every input and hides the result. */
    private void clearForm() {
        spinnerMonth.setSelection(0);
        editUnits.setText("");
        layoutUnits.setError(null);
        seekRebate.setProgress(0);
        cardResult.setVisibility(View.GONE);
        Toast.makeText(this, R.string.msg_cleared, Toast.LENGTH_SHORT).show();
    }

    // ===================== Small helpers =====================

    /** Gets the units text safely (getText() can be null). */
    private String getUnitsText() {
        return editUnits.getText() == null ? "" : editUnits.getText().toString().trim();
    }

    /** Closes the on-screen keyboard after calculating. */
    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void openHistory() {
        startActivity(new Intent(this, HistoryActivity.class));
    }

    // ===================== Top bar menu =====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_history) {
            openHistory();
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
