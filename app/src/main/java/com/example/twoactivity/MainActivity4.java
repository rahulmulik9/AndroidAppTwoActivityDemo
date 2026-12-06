package com.example.twoactivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;
//this is main class for application entry 
public class MainActivity4 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main4);

        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + pad, systemBars.top + pad, systemBars.right + pad, systemBars.bottom + pad);
            return insets;
        });

        double dailyCalories = getIntent().getDoubleExtra("DAILY_CALORIES", 1500.0);
        double weeklyLossRate = getIntent().getDoubleExtra("WEEKLY_LOSS_RATE", 0.8);

        // Fat is fixed at 50g
        double fatGrams = 50.0;

        // Protein starts at 120g for 0.8 kg/week and adds 10g per +0.2 kg/week
        double extraSteps = Math.max(0.0, (weeklyLossRate - 0.8) / 0.2);
        double proteinGrams = 120.0 + (extraSteps * 10.0);

        // Remaining calories go to Carbs (4 kcal/g for protein & carbs, 9 kcal/g for fat)
        double usedCalories = (proteinGrams * 4.0) + (fatGrams * 9.0);
        double remainingCalories = Math.max(0.0, dailyCalories - usedCalories);
        double carbGrams = remainingCalories / 4.0;

        TextView tvSummary4 = findViewById(R.id.tvSummary4);
        TextView tvMacros = findViewById(R.id.tvMacros);
        Button btnHome = findViewById(R.id.pgBtnHome);

        tvSummary4.setText(String.format(Locale.getDefault(),
                "Target Intake: %.0f kcal/day\nWeekly Goal: %.2f kg/week",
                dailyCalories, weeklyLossRate));

        tvMacros.setText(String.format(Locale.getDefault(),
                "Protein: %.0f g (%.0f kcal)\nFat: %.0f g (%.0f kcal)\nCarbs: %.0f g (%.0f kcal)",
                proteinGrams, proteinGrams * 4,
                fatGrams, fatGrams * 9,
                carbGrams, carbGrams * 4));

        // Return cleanly to MainActivity without duplicating screens
        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity4.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }
}
