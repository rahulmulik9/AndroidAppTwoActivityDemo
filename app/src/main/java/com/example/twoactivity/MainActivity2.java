package com.example.twoactivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    private static final double MIN_BMR = 1500;
    private static final double MAX_BMR = 2500;

    double currentBmr = 0.00;
    private TextView tvResult;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main2);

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

        RadioButton rbMale = findViewById(R.id.rbMale);
        EditText etAge = findViewById(R.id.etAge);
        EditText etWeight = findViewById(R.id.etWeight);
        EditText etHeight = findViewById(R.id.etHeight);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        tvResult = findViewById(R.id.tvResult);
        btnNext = findViewById(R.id.pgBtn2);

        btnNext.setEnabled(false);

        btnCalculate.setOnClickListener(v -> {
            String ageStr = etAge.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();
            String heightStr = etHeight.getText().toString().trim();

            if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                showError("Error: Some values are missing");
                return;
            }

            try {
                int age = Integer.parseInt(ageStr);
                double weight = Double.parseDouble(weightStr);
                double height = Double.parseDouble(heightStr);

                if (age <= 0 || weight <= 0 || height <= 0) {
                    showError("Error: Some values are wrong");
                    return;
                }

                double bmr = calculateBmr(weight, height, age, rbMale.isChecked());
                currentBmr = bmr;

                if (bmr >= MIN_BMR && bmr <= MAX_BMR) {
                    showResult(bmr);
                } else {
                    showError(String.format(Locale.getDefault(),
                            "Error: Some values are wrong (BMR: %.0f kcal/day)", bmr));
                }

            } catch (NumberFormatException e) {
                showError("Error: Some values are wrong");
            }
        });

        btnNext.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
            intent.putExtra("USER_BMR", currentBmr);
            startActivity(intent);
        });
    }

    // Mifflin-St Jeor Equation
    private double calculateBmr(double weight, double height, int age, boolean isMale) {
        double bmr = (10 * weight) + (6.25 * height) - (5 * age);
        return bmr + (isMale ? 5 : -161);
    }

    // Red message + Next button disabled
    private void showError(String message) {
        btnNext.setEnabled(false);
        tvResult.setTextColor(Color.RED);
        tvResult.setText(message);
    }

    // Green result + Next button enabled
    private void showResult(double bmr) {
        tvResult.setTextColor(Color.parseColor("#2E7D32")); // Dark green
        tvResult.setText(String.format(Locale.getDefault(), "BMR: %.0f Calories/day", bmr));
        btnNext.setEnabled(true);
    }
}