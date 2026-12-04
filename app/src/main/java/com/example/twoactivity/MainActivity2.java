package com.example.twoactivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {
    double currentBmr = 0.00;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main2);

        // Preserve 24dp padding alongside edge-to-edge system bars
        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + pad,
                    systemBars.top + pad,
                    systemBars.right + pad,
                    systemBars.bottom + pad
            );
            return insets;
        });

        // BMR Calculator setup
        RadioButton rbMale = findViewById(R.id.rbMale);
        EditText etAge = findViewById(R.id.etAge);
        EditText etWeight = findViewById(R.id.etWeight);
        EditText etHeight = findViewById(R.id.etHeight);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        TextView tvResult = findViewById(R.id.tvResult);
        Button btnNext = findViewById(R.id.pgBtn2);

        // Keep Next Page disabled until a valid BMR (1500 - 2500) is calculated
        btnNext.setEnabled(false);

        btnCalculate.setOnClickListener(v -> {
            String ageStr = etAge.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();

            if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                btnNext.setEnabled(false);
                tvResult.setTextColor(Color.RED);
                tvResult.setText("Error: Some values are missing");
                return;
            }

            try {
                int age = Integer.parseInt(ageStr);
                double weight = Double.parseDouble(weightStr);
                double height = Double.parseDouble(heightStr);

                if (age <= 0 || weight <= 0 || height <= 0) {
                    btnNext.setEnabled(false);
                    tvResult.setTextColor(Color.RED);
                    tvResult.setText("Error: Some values are wrong");
                    return;
                }

                // Mifflin-St Jeor Equation
                double bmr = (10 * weight) + (6.25 * height) - (5 * age);
                bmr += rbMale.isChecked() ? 5 : -161;
                currentBmr = bmr;
                if (bmr >= 1500 && bmr <= 2500) {
                    // Valid range: show result and activate Next Page button
                    tvResult.setTextColor(Color.parseColor("#2E7D32")); // Dark green
                    tvResult.setText(String.format(Locale.getDefault(), "BMR: %.0f Calories/day", bmr));
                    btnNext.setEnabled(true);
                } else {
                    // Outside 1500 - 2500 range: show error and keep button disabled
                    tvResult.setTextColor(Color.RED);
                    tvResult.setText(String.format(Locale.getDefault(),
                            "Error: Some values are wrong (BMR: %.0f kcal/day)", bmr));
                    btnNext.setEnabled(false);
                }

            } catch (NumberFormatException e) {
                btnNext.setEnabled(false);
                tvResult.setTextColor(Color.RED);
                tvResult.setText("Error: Some values are wrong");
            }
        });

        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
            intent.putExtra("USER_BMR", currentBmr);
            startActivity(intent);
        });
    }
}