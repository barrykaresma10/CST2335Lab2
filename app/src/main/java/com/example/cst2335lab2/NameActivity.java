
package com.example.cst2335lab2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_name);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left + 8, bars.top + 8,
                            bars.right + 8, bars.bottom + 8);
                    return insets;
                });

        TextView welcomeText = findViewById(R.id.welcomeText);

        Button changeNameButton =
                findViewById(R.id.changeNameButton);

        Button thankYouButton =
                findViewById(R.id.thankYouButton);

        // Retrieve the name from MainActivity.
        String name = getIntent().getStringExtra("userName");

        // Display the personalized welcome message.
        if (name == null || name.trim().isEmpty()) {
            welcomeText.setText(R.string.welcome);
        } else {
            welcomeText.setText(
                    getString(R.string.welcome_name, name));
        }

        // Return to MainActivity to change the name.
        changeNameButton.setOnClickListener(v -> {
            setResult(0);
            finish();
        });

        // Return a successful result to MainActivity.
        thankYouButton.setOnClickListener(v -> {
            setResult(1);
            finish();
        });
    }
}
