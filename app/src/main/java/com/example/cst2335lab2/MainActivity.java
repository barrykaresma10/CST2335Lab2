
package com.example.cst2335lab2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText nameInput;
    private SharedPreferences preferences;

    private static final int REQUEST_NAME = 100;
    private static final String PREFS_NAME = "Lab3Preferences";
    private static final String KEY_NAME = "userName";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left + 8, bars.top + 8,
                            bars.right + 8, bars.bottom + 8);
                    return insets;
                });

        nameInput = findViewById(R.id.nameInput);
        Button nextButton = findViewById(R.id.nextButton);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Load the previously saved name.
        String savedName = preferences.getString(KEY_NAME, "");
        nameInput.setText(savedName);

        // Open NameActivity and pass the entered name.
        nextButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString();

            Intent intent = new Intent(
                    MainActivity.this, NameActivity.class);

            intent.putExtra(KEY_NAME, name);

            startActivityForResult(intent, REQUEST_NAME);
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Save the current name before leaving the activity.
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_NAME, nameInput.getText().toString());
        editor.apply();
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_NAME) {
            if (resultCode == 1) {
                // The user accepted the name.
                finish();
            } else if (resultCode == 0) {
                // Allow the user to change the name.
                nameInput.requestFocus();
                nameInput.selectAll();
            }
        }
    }
}
