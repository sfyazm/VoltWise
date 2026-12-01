package com.ainin.voltwise;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * HistoryActivity (the "Saved Bills" page)
 * ----------------------------------------
 * Shows every saved bill in a ListView (month + final cost only).
 * Tapping a row opens DetailActivity for that bill.
 */
public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listBills;
    private TextView textCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Show the back arrow in the title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        listBills = findViewById(R.id.listBills);
        textCount = findViewById(R.id.textCount);

        // If the list is empty, show this friendly message instead
        listBills.setEmptyView(findViewById(R.id.textEmpty));

        // When a row is tapped, open the detail page and pass the bill's id
        listBills.setOnItemClickListener((parent, view, position, id) -> {
            Bill bill = (Bill) parent.getItemAtPosition(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_BILL_ID, bill.getId());
            startActivity(intent);
        });
    }

    /**
     * onResume runs every time this page comes back on screen
     * (e.g. after editing or deleting in DetailActivity),
     * so the list is always up to date.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        List<Bill> bills = dbHelper.getAllBills();
        listBills.setAdapter(new BillAdapter(this, bills));
        textCount.setText(getString(R.string.history_count, bills.size()));
    }

    /** Makes the back arrow in the title bar work like the phone's back button. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
