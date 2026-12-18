package com.example.unitconverter;

import android.animation.ObjectAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory, spinnerFromUnit, spinnerToUnit;
    private EditText etInputValue;
    private Button btnConvert, btnSwap, btnCopy;
    private TextView tvResult, tvFormulaHint;
    private LinearLayout cardResult;
    private float swapRotation = 0f;

    private final String[] categories = {
            "Length",
            "Weight & Mass",
            "Temperature",
            "Volume"
    };

    // Exact 11 units from your reference image
    private final String[] lengthUnits = {
            "Kilometre",
            "Metre",
            "Centimetre",
            "Millimetre",
            "Micrometre",
            "Nanometre",
            "Mile",
            "Yard",
            "Foot",
            "Inch",
            "Nautical mile"
    };

    private final String[] weightUnits = {
            "Tonne",
            "Kilogram",
            "Gram",
            "Milligram",
            "Microgram",
            "Pound",
            "Ounce"
    };

    private final String[] tempUnits = {
            "Celsius",
            "Fahrenheit",
            "Kelvin"
    };

    private final String[] volumeUnits = {
            "Kilolitre",
            "Litre",
            "Millilitre",
            "Gallon",
            "Quart",
            "Pint",
            "Cup"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getWindow().setStatusBarColor(Color.parseColor("#0D0A1A"));

        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFromUnit = findViewById(R.id.spinnerFromUnit);
        spinnerToUnit = findViewById(R.id.spinnerToUnit);
        etInputValue = findViewById(R.id.etInputValue);
        btnConvert = findViewById(R.id.btnConvert);
        btnSwap = findViewById(R.id.btnSwap);
        btnCopy = findViewById(R.id.btnCopy);
        tvResult = findViewById(R.id.tvResult);
        tvFormulaHint = findViewById(R.id.tvFormulaHint);
        cardResult = findViewById(R.id.cardResult);

        applyUniqueTheme();
        setupButtonAnimations();

        ArrayAdapter<String> categoryAdapter = createStyledSpinnerAdapter(categories);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(position);
                tvResult.setText("0");
                tvFormulaHint.setText("Category updated • Ready to convert");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnConvert.setOnClickListener(v -> {
            animateBounce(v);
            performConversion();
        });

        // Animated 180-degree rotating swap button
        btnSwap.setOnClickListener(v -> {
            swapRotation += 180f;
            ObjectAnimator rotate = ObjectAnimator.ofFloat(btnSwap, "rotation", swapRotation - 180f, swapRotation);
            rotate.setDuration(300);
            rotate.setInterpolator(new OvershootInterpolator());
            rotate.start();

            int fromPos = spinnerFromUnit.getSelectedItemPosition();
            int toPos = spinnerToUnit.getSelectedItemPosition();
            spinnerFromUnit.setSelection(toPos);
            spinnerToUnit.setSelection(fromPos);

            if (!etInputValue.getText().toString().trim().isEmpty()) {
                performConversion();
            }
        });

        btnCopy.setOnClickListener(v -> {
            animateBounce(v);
            String currentResult = tvResult.getText().toString();
            if (currentResult.equals("0")) {
                Toast.makeText(this, "Convert a value first", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Converted Result", currentResult);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied: " + currentResult, Toast.LENGTH_SHORT).show();
        });
    }

    private void applyUniqueTheme() {
        TextView tvBadge = findViewById(R.id.tvBadge);
        TextView tvFormulaTag = findViewById(R.id.tvFormulaTag);
        LinearLayout cardCategory = findViewById(R.id.cardCategory);
        LinearLayout cardInput = findViewById(R.id.cardInput);

        tvBadge.setBackground(createRoundedBox("#1E1836", "#5B21B6", 20));
        cardCategory.setBackground(createRoundedBox("#1A152E", "#312952", 18));
        cardInput.setBackground(createRoundedBox("#1A152E", "#312952", 18));

        etInputValue.setBackground(createRoundedBox("#110D24", "#4C1D95", 12));
        spinnerCategory.setBackground(createRoundedBox("#110D24", "#3B3261", 12));
        spinnerFromUnit.setBackground(createRoundedBox("#110D24", "#3B3261", 12));
        spinnerToUnit.setBackground(createRoundedBox("#110D24", "#3B3261", 12));

        // Circular Swap Button
        GradientDrawable swapCircle = new GradientDrawable();
        swapCircle.setShape(GradientDrawable.OVAL);
        swapCircle.setColor(Color.parseColor("#2E2452"));
        swapCircle.setStroke(dpToPx(1.5f), Color.parseColor("#8B5CF6"));
        btnSwap.setBackgroundTintList(null);
        btnSwap.setBackground(swapCircle);

        // Gradient Convert Button (Violet to Coral-Pink)
        GradientDrawable convertGrad = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#7C3AED"), Color.parseColor("#EC4899")}
        );
        convertGrad.setCornerRadius(dpToPx(14));
        btnConvert.setBackgroundTintList(null);
        btnConvert.setBackground(convertGrad);

        // Copy pill button
        btnCopy.setBackgroundTintList(null);
        btnCopy.setBackground(createRoundedBox("#4C1D95", "#8B5CF6", 10));

        // Warm Amber Formula Tag (like Google reference)
        GradientDrawable tagBg = new GradientDrawable();
        tagBg.setColor(Color.parseColor("#FBBF24"));
        tagBg.setCornerRadius(dpToPx(6));
        tvFormulaTag.setBackground(tagBg);

        // Result Card Gradient
        GradientDrawable resultGrad = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#2E1065"), Color.parseColor("#1A152E")}
        );
        resultGrad.setCornerRadius(dpToPx(18));
        resultGrad.setStroke(dpToPx(1.5f), Color.parseColor("#A855F7"));
        cardResult.setBackground(resultGrad);
    }

    private void setupButtonAnimations() {
        View.OnTouchListener pressTouchListener = (v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        };
        btnConvert.setOnTouchListener(pressTouchListener);
        btnSwap.setOnTouchListener(pressTouchListener);
        btnCopy.setOnTouchListener(pressTouchListener);
    }

    private void animateBounce(View view) {
        view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).withEndAction(() ->
                view.animate().scaleX(1f).scaleY(1f).setDuration(150).setInterpolator(new OvershootInterpolator()).start()
        ).start();
    }

    private void animateResultCard() {
        cardResult.setScaleX(0.96f);
        cardResult.setScaleY(0.96f);
        cardResult.setAlpha(0.75f);
        cardResult.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(240)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private GradientDrawable createRoundedBox(String fillHex, String strokeHex, float radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(fillHex));
        shape.setCornerRadius(dpToPx(radiusDp));
        shape.setStroke(dpToPx(1.2f), Color.parseColor(strokeHex));
        return shape;
    }

    private int dpToPx(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private ArrayAdapter<String> createStyledSpinnerAdapter(String[] items) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#FFFFFF"));
                tv.setTextSize(15f);
                tv.setTypeface(null, Typeface.BOLD);
                return tv;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setBackgroundColor(Color.parseColor("#1A152E"));
                tv.setTextColor(Color.parseColor("#F3E8FF"));
                tv.setPadding(dpToPx(16), dpToPx(13), dpToPx(16), dpToPx(13));
                tv.setTextSize(15f);
                return tv;
            }
        };
    }

    private void updateUnitSpinners(int categoryIndex) {
        String[] selectedUnits;
        switch (categoryIndex) {
            case 0: selectedUnits = lengthUnits; break;
            case 1: selectedUnits = weightUnits; break;
            case 2: selectedUnits = tempUnits; break;
            default: selectedUnits = volumeUnits; break;
        }

        ArrayAdapter<String> unitAdapter = createStyledSpinnerAdapter(selectedUnits);
        spinnerFromUnit.setAdapter(unitAdapter);
        spinnerToUnit.setAdapter(unitAdapter);

        if (categoryIndex == 0 && selectedUnits.length > 9) {
            // Default Kilometre -> Inch like your screenshot!
            spinnerFromUnit.setSelection(0);
            spinnerToUnit.setSelection(9);
        } else if (selectedUnits.length > 1) {
            spinnerToUnit.setSelection(1);
        }
    }

    private void performConversion() {
        String inputStr = etInputValue.getText().toString().trim();

        if (inputStr.isEmpty()) {
            Toast.makeText(this, "Please enter a numeric value", Toast.LENGTH_SHORT).show();
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(inputStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number! Please enter digits only", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryPos = spinnerCategory.getSelectedItemPosition();
        String fromUnit = spinnerFromUnit.getSelectedItem().toString();
        String toUnit = spinnerToUnit.getSelectedItem().toString();

        double result;
        double unitFactor = 1.0;

        switch (categoryPos) {
            case 0:
                result = convertLength(inputValue, fromUnit, toUnit);
                unitFactor = convertLength(1.0, fromUnit, toUnit);
                break;
            case 1:
                result = convertWeight(inputValue, fromUnit, toUnit);
                unitFactor = convertWeight(1.0, fromUnit, toUnit);
                break;
            case 2:
                result = convertTemperature(inputValue, fromUnit, toUnit);
                break;
            default:
                result = convertVolume(inputValue, fromUnit, toUnit);
                unitFactor = convertVolume(1.0, fromUnit, toUnit);
                break;
        }

        DecimalFormat df = new DecimalFormat("#.######");
        String formattedResult = df.format(result) + " " + toUnit;
        tvResult.setText(formattedResult);

        if (categoryPos == 2) {
            tvFormulaHint.setText("Converted " + fromUnit + " to " + toUnit);
        } else {
            String factorStr = df.format(unitFactor);
            tvFormulaHint.setText("1 " + fromUnit + " = " + factorStr + " " + toUnit);
        }

        animateResultCard();
    }

    // All 11 Length Units from your screenshot
    private double convertLength(double value, String from, String to) {
        double meters;
        switch (from) {
            case "Kilometre": meters = value * 1000.0; break;
            case "Centimetre": meters = value / 100.0; break;
            case "Millimetre": meters = value / 1000.0; break;
            case "Micrometre": meters = value / 1_000_000.0; break;
            case "Nanometre": meters = value / 1_000_000_000.0; break;
            case "Mile": meters = value * 1609.344; break;
            case "Yard": meters = value * 0.9144; break;
            case "Foot": meters = value * 0.3048; break;
            case "Inch": meters = value * 0.0254; break;
            case "Nautical mile": meters = value * 1852.0; break;
            default: meters = value; break; // Metre
        }

        switch (to) {
            case "Kilometre": return meters / 1000.0;
            case "Centimetre": return meters * 100.0;
            case "Millimetre": return meters * 1000.0;
            case "Micrometre": return meters * 1_000_000.0;
            case "Nanometre": return meters * 1_000_000_000.0;
            case "Mile": return meters / 1609.344;
            case "Yard": return meters / 0.9144;
            case "Foot": return meters / 0.3048;
            case "Inch": return meters / 0.0254;
            case "Nautical mile": return meters / 1852.0;
            default: return meters; // Metre
        }
    }

    private double convertWeight(double value, String from, String to) {
        double grams;
        switch (from) {
            case "Tonne": grams = value * 1_000_000.0; break;
            case "Kilogram": grams = value * 1000.0; break;
            case "Milligram": grams = value / 1000.0; break;
            case "Microgram": grams = value / 1_000_000.0; break;
            case "Pound": grams = value * 453.59237; break;
            case "Ounce": grams = value * 28.3495231; break;
            default: grams = value; break; // Gram
        }

        switch (to) {
            case "Tonne": return grams / 1_000_000.0;
            case "Kilogram": return grams / 1000.0;
            case "Milligram": return grams * 1000.0;
            case "Microgram": return grams * 1_000_000.0;
            case "Pound": return grams / 453.59237;
            case "Ounce": return grams / 28.3495231;
            default: return grams; // Gram
        }
    }

    private double convertTemperature(double value, String from, String to) {
        double celsius;
        switch (from) {
            case "Fahrenheit": celsius = (value - 32.0) * 5.0 / 9.0; break;
            case "Kelvin": celsius = value - 273.15; break;
            default: celsius = value; break;
        }
        switch (to) {
            case "Fahrenheit": return (celsius * 9.0 / 5.0) + 32.0;
            case "Kelvin": return celsius + 273.15;
            default: return celsius;
        }
    }

    private double convertVolume(double value, String from, String to) {
        double liters;
        switch (from) {
            case "Kilolitre": liters = value * 1000.0; break;
            case "Millilitre": liters = value / 1000.0; break;
            case "Gallon": liters = value * 3.78541178; break;
            case "Quart": liters = value * 0.946352946; break;
            case "Pint": liters = value * 0.473176473; break;
            case "Cup": liters = value * 0.236588236; break;
            default: liters = value; break;
        }

        switch (to) {
            case "Kilolitre": return liters / 1000.0;
            case "Millilitre": return liters * 1000.0;
            case "Gallon": return liters / 3.78541178;
            case "Quart": return liters / 0.946352946;
            case "Pint": return liters / 0.473176473;
            case "Cup": return liters / 0.236588236;
            default: return liters;
        }
    }
}

