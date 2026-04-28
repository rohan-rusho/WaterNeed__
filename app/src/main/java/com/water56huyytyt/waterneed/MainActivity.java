package com.water56huyytyt.waterneed;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWeight;
    private Spinner spinnerActivityLevel;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWeight = findViewById(R.id.editTextWeight);
        spinnerActivityLevel = findViewById(R.id.spinnerActivityLevel);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        // Setup activity level spinner
        String[] activityLevels = {"Sedentary", "Lightly Active", "Moderately Active", "Very Active", "Extremely Active"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, activityLevels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerActivityLevel.setAdapter(adapter);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Daily water need will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWaterNeed();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWaterNeed() {
        String weightStr = editTextWeight.getText().toString().trim();

        if (weightStr.isEmpty()) {
            Toast.makeText(this, "Enter your weight in kg.", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        String activityLevel = spinnerActivityLevel.getSelectedItem().toString();

        if (weight <= 0) {
            resultText = "Please enter a valid positive weight.";
        } else {
            double baseWater = weight * 35; // Base: 35ml per kg
            double multiplier = 1.0;

            switch (activityLevel) {
                case "Sedentary":
                    multiplier = 1.0;
                    break;
                case "Lightly Active":
                    multiplier = 1.1;
                    break;
                case "Moderately Active":
                    multiplier = 1.3;
                    break;
                case "Very Active":
                    multiplier = 1.5;
                    break;
                case "Extremely Active":
                    multiplier = 1.8;
                    break;
            }

            double dailyWaterNeed = baseWater * multiplier;
            double liters = dailyWaterNeed / 1000;
            int glasses = (int) Math.ceil(dailyWaterNeed / 250);

            resultText = "Weight: " + String.format("%.2f", weight) + " kg\n"
                    + "Activity: " + activityLevel + "\n"
                    + "Daily Water: " + String.format("%.2f", liters) + " L\n"
                    + "Or: " + glasses + " glasses (250ml)";
        }

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WaterNeed Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWeight.setText("");
        spinnerActivityLevel.setSelection(0);
        resultText = "";
        textResult.setText("Daily water need will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}