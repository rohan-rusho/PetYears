package com.wSharukKhanWallpaper_10949832;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerPetType;
    private EditText inputHumanYears;
    private Button btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPetYearsResult, textPetYearsDetail;

    private static final String[] PET_TYPES = {
            "Dog", "Cat", "Rabbit", "Hamster", "Horse", "Parrot"
    };

    private static final Map<String, PetAgeFormula> PET_AGE_FORMULA = new HashMap<>();
    static {
        PET_AGE_FORMULA.put("Dog", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // Common estimate: 1st year = 15, 2nd = 9, then +5 per year
                if (humanYears <= 0) return 0;
                if (humanYears == 1) return 15;
                if (humanYears == 2) return 24;
                return 24 + (humanYears - 2) * 5;
            }
        });
        PET_AGE_FORMULA.put("Cat", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // 1st year = 15, 2nd = 9, then +4 each year
                if (humanYears <= 0) return 0;
                if (humanYears == 1) return 15;
                if (humanYears == 2) return 24;
                return 24 + (humanYears - 2) * 4;
            }
        });
        PET_AGE_FORMULA.put("Rabbit", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // Rabbits: ~8 per human year
                return humanYears * 8;
            }
        });
        PET_AGE_FORMULA.put("Hamster", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // Hamsters: ~25 per human year (short life)
                return humanYears * 25;
            }
        });
        PET_AGE_FORMULA.put("Horse", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // Horses: 1st year ~6.5, 2nd ~6.5, then ~2.5 each year
                if (humanYears <= 0) return 0;
                if (humanYears == 1) return 6.5;
                if (humanYears == 2) return 13;
                return 13 + (humanYears - 2) * 2.5;
            }
        });
        PET_AGE_FORMULA.put("Parrot", new PetAgeFormula() {
            @Override
            public double toPetYears(double humanYears) {
                // Parrots: ~4 per human year (long-lived)
                return humanYears * 4;
            }
        });
    }

    private interface PetAgeFormula {
        double toPetYears(double humanYears);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerPetType = findViewById(R.id.spinnerPetType);
        inputHumanYears = findViewById(R.id.inputHumanYears);
        btnCalculate = findViewById(R.id.btnCalculatePetYears);
        btnCopy = findViewById(R.id.btnCopyPetYears);
        btnShare = findViewById(R.id.btnSharePetYears);
        btnReset = findViewById(R.id.btnResetPetYears);
        resultCard = findViewById(R.id.resultCardPetYears);
        textPetYearsResult = findViewById(R.id.textPetYearsResult);
        textPetYearsDetail = findViewById(R.id.textPetYearsDetail);

        // Spinner setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, PET_TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPetType.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculatePetYears());

        btnReset.setOnClickListener(v -> {
            inputHumanYears.setText("");
            spinnerPetType.setSelection(0);
            resultCard.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(v -> {
            String payload = textPetYearsResult.getText().toString() + "\n" +
                    textPetYearsDetail.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("PetYears Result", payload);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String payload = textPetYearsResult.getText().toString() + "\n" +
                    textPetYearsDetail.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, payload);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void calculatePetYears() {
        String petType = spinnerPetType.getSelectedItem().toString();
        String yearsStr = inputHumanYears.getText().toString().trim();

        if (TextUtils.isEmpty(yearsStr)) {
            inputHumanYears.setError("Enter age in human years");
            return;
        }

        double humanYears;
        try {
            humanYears = Double.parseDouble(yearsStr);
        } catch (NumberFormatException ex) {
            inputHumanYears.setError("Invalid number");
            return;
        }

        PetAgeFormula formula = PET_AGE_FORMULA.get(petType);
        if (formula == null) {
            textPetYearsResult.setText("Pet Age: --");
            textPetYearsDetail.setText("Unknown pet type");
            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        double petYears = formula.toPetYears(humanYears);

        textPetYearsResult.setText("Pet Age: " + String.format(Locale.US, "%.1f", petYears));
        textPetYearsDetail.setText(
                "Type: " + petType + "\nHuman Years: " + humanYears +
                        "\nEquivalent Pet Years: " + String.format(Locale.US, "%.1f", petYears));
        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }
}