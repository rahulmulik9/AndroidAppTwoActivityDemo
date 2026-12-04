package com.example.twoactivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity3 extends AppCompatActivity {

    private double targetDailyCalories = 0;
    private double weeklyLossRate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main3);

        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + pad, systemBars.top + pad, systemBars.right + pad, systemBars.bottom + pad);
            return insets;
        });

        // Receive BMR from MainActivity2 (defaults to 1800 if opened directly)
        double userBmr = getIntent().getDoubleExtra("USER_BMR", 1800.0);

        TextView tvBmrDisplay = findViewById(R.id.tvBmrDisplay);
        EditText etWeightLoss = findViewById(R.id.etWeightLoss);
        EditText etDays = findViewById(R.id.etDays);
        Button btnCalcIntake = findViewById(R.id.btnCalcIntake);
        TextView tvIntakeResult = findViewById(R.id.tvIntakeResult);
        Button btnNext4 = findViewById(R.id.pgBtn3);

        tvBmrDisplay.setText(String.format(Locale.getDefault(), "Your Base BMR: %.0f kcal/day", userBmr));
        btnNext4.setEnabled(false);

        btnCalcIntake.setOnClickListener(v -> {
            String lossStr = etWeightLoss.getText().toString().trim();
            String daysStr = etDays.getText().toString().trim();

            if (lossStr.isEmpty() || daysStr.isEmpty()) {
                btnNext4.setEnabled(false);
                tvIntakeResult.setTextColor(Color.RED);
                tvIntakeResult.setText("Error: Please enter both weight and days.");
                return;
            }

            try {
                double lossKg = Double.parseDouble(lossStr);
                int days = Integer.parseInt(daysStr);

                if (lossKg <= 0 || days <= 0) {
                    btnNext4.setEnabled(false);
                    tvIntakeResult.setTextColor(Color.RED);
                    tvIntakeResult.setText("Error: Values must be greater than zero.");
                    return;
                }

                // Calculate weekly weight loss pace (kg per 7 days)
                weeklyLossRate = (lossKg / days) * 7.0;

                // 1 kg fat ≈ 7700 kcal
                double dailyDeficit = (lossKg * 7700.0) / days;
                double rawIntake = userBmr - dailyDeficit;
                targetDailyCalories = Math.max(1200.0, rawIntake); // Safe minimum floor

                if (weeklyLossRate > 1.5) {
                    // Strictly more than 1.5 kg per 7 days -> block 4th page
                    btnNext4.setEnabled(false);
                    tvIntakeResult.setTextColor(Color.RED);
                    tvIntakeResult.setText(String.format(Locale.getDefault(),
                            "Unsafe Pace (%.2f kg/week)!\nExceeds 1.5 kg per 7 days. Increase your days to proceed.",
                            weeklyLossRate));
                } else if (Math.abs(weeklyLossRate - 1.5) < 0.01) {
                    // Exactly ~1.5 kg per 7 days -> advise not to do, but allow if desired
                    btnNext4.setEnabled(true);
                    tvIntakeResult.setTextColor(Color.parseColor("#E65100")); // Warning Orange
                    tvIntakeResult.setText(String.format(Locale.getDefault(),
                            "Advisory: Losing 1.5 kg per 7 days is aggressive and not recommended.\nDaily Intake: %.0f kcal/day",
                            targetDailyCalories));
                } else {
                    // Safe pace (< 1.5 kg per 7 days)
                    btnNext4.setEnabled(true);
                    tvIntakeResult.setTextColor(Color.parseColor("#2E7D32")); // Green
                    tvIntakeResult.setText(String.format(Locale.getDefault(),
                            "Safe Pace: %.2f kg/week\nRecommended Daily Intake: %.0f kcal/day",
                            weeklyLossRate, targetDailyCalories));
                }

            } catch (NumberFormatException e) {
                btnNext4.setEnabled(false);
                tvIntakeResult.setTextColor(Color.RED);
                tvIntakeResult.setText("Error: Invalid number format.");
            }
        });

        btnNext4.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity3.this, MainActivity4.class);
            intent.putExtra("DAILY_CALORIES", targetDailyCalories);
            intent.putExtra("WEEKLY_LOSS_RATE", weeklyLossRate);
            startActivity(intent);
        });
    }
}
