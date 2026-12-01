package com.ainin.voltwise;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * BillAdapter
 * -----------
 * A ListView cannot read Bill objects by itself. The adapter is the
 * "translator" that takes each Bill and fills in one row layout
 * (item_bill.xml) showing ONLY the month and the final cost,
 * as required by the assignment.
 */
public class BillAdapter extends ArrayAdapter<Bill> {

    public BillAdapter(@NonNull Context context, @NonNull List<Bill> bills) {
        // 0 = we provide our own row layout in getView()
        super(context, 0, bills);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // Reuse an old row if Android gives us one (saves memory when scrolling)
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_bill, parent, false);
        }

        Bill bill = getItem(position); // the bill for this row

        TextView textMonth = convertView.findViewById(R.id.textItemMonth);
        TextView textFinalCost = convertView.findViewById(R.id.textItemFinalCost);

        if (bill != null) {
            textMonth.setText(bill.getMonth());
            textFinalCost.setText(BillCalculator.formatRM(bill.getFinalCost()));
        }
        return convertView;
    }
}
