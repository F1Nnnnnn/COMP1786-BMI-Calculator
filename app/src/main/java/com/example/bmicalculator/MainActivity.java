
package com.example.bmicalculator;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtWeight, edtHeight;
    private Spinner spWeightUnit, spHeightUnit;
    private TextView txtResult, txtCategory;
    private int defaultCategoryColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        // Connect Java code to XML views
        edtWeight = findViewById(R.id.edtWeight);
        edtHeight = findViewById(R.id.edtHeight);

        spWeightUnit = findViewById(R.id.spWeightUnit);
        spHeightUnit = findViewById(R.id.spHeightUnit);

        txtResult = findViewById(R.id.txtResult);
        txtCategory = findViewById(R.id.txtCategory);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnReset = findViewById(R.id.btnReset);

        defaultCategoryColor = txtCategory.getCurrentTextColor();

        // Weight units
        String[] weightUnits = {"kg", "lb"};

        ArrayAdapter<String> weightAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        weightUnits);

        weightAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spWeightUnit.setAdapter(weightAdapter);

        // Height units
        String[] heightUnits = {"cm", "m", "in", "ft"};

        ArrayAdapter<String> heightAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item,
                        heightUnits);

        heightAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spHeightUnit.setAdapter(heightAdapter);

        // Button click events
        btnCalculate.setOnClickListener(v -> calculateBMI());
        btnReset.setOnClickListener(v -> resetForm());
    }

    private void calculateBMI() {

        edtWeight.setError(null);
        edtHeight.setError(null);
        clearResult();

        String weightInput = edtWeight.getText().toString().trim();
        String heightInput = edtHeight.getText().toString().trim();

        // Validate empty fields
        if (weightInput.isEmpty()) {
            edtWeight.setError("Please enter your weight");
            edtWeight.requestFocus();
            return;
        }

        if (heightInput.isEmpty()) {
            edtHeight.setError("Please enter your height");
            edtHeight.requestFocus();
            return;
        }

        double weight;
        double height;

        // Validate numeric input
        try {
            weight = Double.parseDouble(weightInput.replace(',', '.'));
        } catch (NumberFormatException e) {
            edtWeight.setError("Invalid weight");
            return;
        }

        try {
            height = Double.parseDouble(heightInput.replace(',', '.'));
        } catch (NumberFormatException e) {
            edtHeight.setError("Invalid height");
            return;
        }

        // Convert weight to kilograms
        String weightUnit =
                spWeightUnit.getSelectedItem().toString();

        if (weightUnit.equals("lb")) {
            weight = weight * 0.45359237;
        }

        // Convert height to metres
        String heightUnit =
                spHeightUnit.getSelectedItem().toString();

        switch (heightUnit) {
            case "cm":
                height = height / 100;
                break;

            case "in":
                height = height * 0.0254;
                break;

            case "ft":
                height = height * 0.3048;
                break;
        }

        // Validate reasonable input ranges
        if (!Double.isFinite(weight)
                || weight < 20 || weight > 350) {
            edtWeight.setError("Weight must be between 20 and 350 kg");
            return;
        }

        if (!Double.isFinite(height)
                || height < 0.8 || height > 2.5) {
            edtHeight.setError("Height must be between 0.8 and 2.5 m");
            return;
        }

        // Calculate BMI
        double bmi = weight / (height * height);

        txtResult.setText(
                String.format(Locale.US, "Your BMI: %.2f", bmi));

        // Display BMI category and colour
        if (bmi < 18.5) {
            txtCategory.setText("Underweight");
            txtCategory.setTextColor(Color.rgb(33, 150, 243));

        } else if (bmi < 25) {
            txtCategory.setText("Normal weight");
            txtCategory.setTextColor(Color.rgb(46, 158, 70));

        } else if (bmi < 30) {
            txtCategory.setText("Overweight");
            txtCategory.setTextColor(Color.rgb(230, 126, 0));

        } else {
            txtCategory.setText("Obesity");
            txtCategory.setTextColor(Color.rgb(211, 47, 47));
        }
    }

    private void clearResult() {
        txtResult.setText("Your BMI: --");
        txtCategory.setText("Health category");
        txtCategory.setTextColor(defaultCategoryColor);
    }

    private void resetForm() {
        edtWeight.setText("");
        edtHeight.setText("");

        edtWeight.setError(null);
        edtHeight.setError(null);

        spWeightUnit.setSelection(0);
        spHeightUnit.setSelection(0);

        clearResult();
    }
}
