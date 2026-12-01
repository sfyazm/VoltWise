package com.ainin.voltwise;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * AboutActivity
 * -------------
 * Shows student info (photo, name, ID, course), the app description,
 * a clickable GitHub link, how-to-use instructions and copyright.
 *
 * Everything is set in activity_about.xml and strings.xml,
 * so this class only needs to load the layout.
 * The link becomes clickable because of android:autoLink="web" in the XML.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
