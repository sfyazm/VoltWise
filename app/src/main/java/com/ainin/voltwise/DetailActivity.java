package com.ainin.voltwise;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * DetailActivity (the "Bill Details" page)
 * ----------------------------------------
 * Top card : shows ALL info of one bill
 *            (month, units, total charges, rebate, final cost).
 * Bottom card: lets the user EDIT the bill (UPDATE) or DELETE it.
 */
public class DetailActivity extends AppCompatActivity {

    // Key used to pass the bill id from HistoryActivity to here
    public static final String EXTRA_BILL_ID = "extra_bill_id";

    private DatabaseHelper dbHelper;
    private Bill bill; // the bill we are looking at

    // Detail views (read only)
    private TextView textDetailMonth, textDetailUnits, textDetailTotal,
            textDetailRebate, textDetailFinal;

    // Edit views
    private Spinner spinnerEditMonth;
    private TextInputLayout layoutEditUnits;
    private TextInputEditText editEditUnits;
    private SeekBar seekEditRebate;
    private TextView textEditRebateValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        // Get the id that HistoryActivity sent us, then load that bill
        int billId = getIntent().getIntExtra(EXTRA_BILL_ID, -1);
        bill = dbHelper.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish(); // close this page
            return;
        }

        // Connect views
        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailUnits = findViewById(R.id.textDetailUnits);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailFinal = findViewById(R.id.textDetailFinal);
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        layoutEditUnits = findViewById(R.id.layoutEditUnits);
        editEditUnits = findViewById(R.id.editEditUnits);
        seekEditRebate = findViewById(R.id.seekEditRebate);
        textEditRebateValue = findViewById(R.id.textEditRebateValue);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        // Month dropdown (same list as the main page)
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(monthAdapter);

        // Live % label for the slider
        seekEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textEditRebateValue.setText(BillCalculator.formatPercent(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        showDetails();
        fillEditForm();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    /** Puts the bill's values into the top (read only) card. */
    private void showDetails() {
        textDetailMonth.setText(bill.getMonth());
        textDetailUnits.setText(getString(R.string.units_value, bill.getUnits()));
        textDetailTotal.setText(BillCalculator.formatRM(bill.getTotalCharges()));
        textDetailRebate.setText(BillCalculator.formatPercent(bill.getRebate()));
        textDetailFinal.setText(BillCalculator.formatRM(bill.getFinalCost()));
    }

    /** Pre-fills the edit form with the current values so the user can change them. */
    private void fillEditForm() {
        // Find which position in the month list matches this bill's month
        String[] months = getResources().getStringArray(R.array.months);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.getMonth())) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }
        editEditUnits.setText(String.valueOf(bill.getUnits()));
        seekEditRebate.setProgress((int) bill.getRebate());
        textEditRebateValue.setText(BillCalculator.formatPercent(bill.getRebate()));
    }

    /** Checks the edited values, recalculates, and saves the changes. */
    private void updateRecord() {
        // 1. Validate month
        if (spinnerEditMonth.getSelectedItemPosition() == 0) {
            View selected = spinnerEditMonth.getSelectedView();
            if (selected instanceof TextView) {
                ((TextView) selected).setError(getString(R.string.error_month));
            }
            Toast.makeText(this, R.string.error_month, Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Validate units
        String unitsText = editEditUnits.getText() == null ? "" : editEditUnits.getText().toString().trim();
        String unitsError = BillCalculator.validateUnits(unitsText);
        layoutEditUnits.setError(unitsError);
        if (unitsError != null) {
            editEditUnits.requestFocus();
            return;
        }

        // 3. Recalculate with the new values
        int units = Integer.parseInt(unitsText);
        double rebate = seekEditRebate.getProgress();
        double total = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        // 4. Put the new values into the bill object and save to database
        bill.setMonth(spinnerEditMonth.getSelectedItem().toString());
        bill.setUnits(units);
        bill.setRebate(rebate);
        bill.setTotalCharges(total);
        bill.setFinalCost(finalCost);

        if (dbHelper.updateBill(bill) > 0) {
            showDetails(); // refresh the top card
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /** Asks "Are you sure?" before deleting (good design practice). */
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, bill.getMonth()))
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    dbHelper.deleteBill(bill.getId());
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish(); // go back to the list (it refreshes in onResume)
                })
                .setNegativeButton(R.string.action_cancel, null) // null = just close
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
