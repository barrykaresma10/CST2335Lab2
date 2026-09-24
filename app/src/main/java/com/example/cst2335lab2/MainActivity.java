package com.example.cst2335lab2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main_contraint);

        TextView textView = findViewById(R.id.textView);
        EditText editText = findViewById(R.id.editText);
        Button button = findViewById(R.id.button);
        CheckBox checkBox = findViewById(R.id.checkBox);

        // Press Me button
        button.setOnClickListener(v -> {

            // Put the EditText text into the TextView
            textView.setText(editText.getText().toString());

            // Show Toast
            Toast.makeText(
                    MainActivity.this,
                    getResources().getString(R.string.toast_message),
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Checkbox changed listener
        checkBox.setOnCheckedChangeListener((cb, b) -> {

            String state;

            if (b) {
                state = getResources().getString(R.string.on);
            } else {
                state = getResources().getString(R.string.off);
            }

            Snackbar.make(
                    cb,
                    getResources().getString(R.string.checkbox_now) + " " + state,
                    Snackbar.LENGTH_LONG
            ).setAction(
                    getResources().getString(R.string.undo),
                    click -> cb.setChecked(!b)
            ).show();
        });
    }
}