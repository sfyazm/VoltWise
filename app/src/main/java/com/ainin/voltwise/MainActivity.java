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

public class MainActivity extends AppCompatActivity {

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

    private DatabaseHelper dbHelper;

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

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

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

        btnCalculate.setOnClickListener(v -> calculateAndShow());
        btnSave.setOnClickListener(v -> saveRecord());
        btnClear.setOnClickListener(v -> clearForm());
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Check the month
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            View selected = spinnerMonth.getSelectedView();
            if (selected instanceof TextView) {
                ((TextView) selected).setError(getString(R.string.error_month));
            }
            Toast.makeText(this, R.string.error_month, Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Check the units
        String unitsError = BillCalculator.validateUnits(getUnitsText());
        layoutUnits.setError(unitsError);
        if (unitsError != null) {
            if (isValid) {
                editUnits.requestFocus();
            }
            isValid = false;
        }
        return isValid;
    }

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

        // Show the outputs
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

    private void saveRecord() {
        if (!calculateAndShow()) {
            return;
        }

        Bill bill = new Bill(currentMonth, currentUnits, currentRebate, currentTotal, currentFinal);
        long newId = dbHelper.insertBill(bill);

        if (newId == -1) {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show();
        } else {
            Snackbar.make(findViewById(android.R.id.content),
                            getString(R.string.msg_saved, currentMonth), Snackbar.LENGTH_LONG)
                    .setAction(R.string.action_view, v -> openHistory())
                    .show();
        }
    }

    private void clearForm() {
        spinnerMonth.setSelection(0);
        editUnits.setText("");
        layoutUnits.setError(null);
        seekRebate.setProgress(0);
        cardResult.setVisibility(View.GONE);
        Toast.makeText(this, R.string.msg_cleared, Toast.LENGTH_SHORT).show();
    }

    private String getUnitsText() {
        return editUnits.getText() == null ? "" : editUnits.getText().toString().trim();
    }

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
