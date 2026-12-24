package com.example.talent_k24411te;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final double KG_TO_LBS = 2.20462262;
    private static final double CM_TO_INCHES = 0.39370079;
    private static final double BMI_HEALTHY_MIN = 18.5;
    private static final double BMI_HEALTHY_MAX = 24.9;
    private static final float SCALE_BMI_MIN = 12.0f;
    private static final float SCALE_BMI_SPAN = 28.0f;

    private MaterialButtonToggleGroup toggleUnit;
    private TextInputLayout tilWeight;
    private TextInputLayout tilHeight;
    private TextInputEditText etWeight;
    private TextInputEditText etHeight;
    private MaterialButton btnCalculate;
    private MaterialButton btnReset;
    private MaterialCardView btnProfile;

    private MaterialCardView cardResult;
    private TextView tvBmiValue;
    private MaterialCardView cardCategoryBadge;
    private TextView tvBmiCategory;
    private View viewBmiIndicator;
    private TextView tvHealthyRange;
    private TextView tvBmiAdvice;

    private boolean isMetric = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean isAuth = ActivityLogin.isAuthenticated()
                && getIntent().getBooleanExtra(ActivityLogin.EXTRA_AUTHENTICATED, false);
        if (!isAuth) {
            Intent loginIntent = new Intent(this, ActivityLogin.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        toggleUnit = findViewById(R.id.toggleUnit);
        tilWeight = findViewById(R.id.tilWeight);
        tilHeight = findViewById(R.id.tilHeight);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnProfile = findViewById(R.id.btnProfile);

        cardResult = findViewById(R.id.cardResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        cardCategoryBadge = findViewById(R.id.cardCategoryBadge);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        viewBmiIndicator = findViewById(R.id.viewBmiIndicator);
        tvHealthyRange = findViewById(R.id.tvHealthyRange);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);
    }

    private void setupListeners() {
        toggleUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            boolean metricSelected = checkedId == R.id.btnMetric;
            if (metricSelected != isMetric) {
                switchUnitSystem(metricSelected);
            }
        });

        etWeight.addTextChangedListener(createErrorClearingWatcher(tilWeight));
        etHeight.addTextChangedListener(createErrorClearingWatcher(tilHeight));

        etHeight.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculateAndDisplayBmi();
                return true;
            }
            return false;
        });

        btnCalculate.setOnClickListener(v -> calculateAndDisplayBmi());
        btnReset.setOnClickListener(v -> resetForm());
        btnProfile.setOnClickListener(v -> v.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(75)
                .withEndAction(() -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(75).start();
                    openProfileScreen();
                })
                .start());
    }

    private void openProfileScreen() {
        Intent intent = new Intent(this, ActivityProfile.class);
        intent.putExtra(ActivityLogin.EXTRA_AUTHENTICATED, true);
        ActivityOptions options = ActivityOptions.makeCustomAnimation(
                this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private TextWatcher createErrorClearingWatcher(TextInputLayout inputLayout) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                inputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    private void switchUnitSystem(boolean toMetric) {
        convertFieldValue(etWeight, toMetric ? (1.0 / KG_TO_LBS) : KG_TO_LBS);
        convertFieldValue(etHeight, toMetric ? (1.0 / CM_TO_INCHES) : CM_TO_INCHES);

        isMetric = toMetric;
        tilWeight.setSuffixText(getString(isMetric ? R.string.suffix_kg : R.string.suffix_lbs));
        tilHeight.setSuffixText(getString(isMetric ? R.string.suffix_cm : R.string.suffix_in));
        tilWeight.setError(null);
        tilHeight.setError(null);

        if (cardResult.getVisibility() == View.VISIBLE) {
            calculateAndDisplayBmi();
        }
    }

    private void convertFieldValue(TextInputEditText editText, double factor) {
        String text = editText.getText() != null ? editText.getText().toString().trim() : "";
        if (text.isEmpty()) {
            return;
        }
        try {
            double value = Double.parseDouble(text);
            if (value > 0) {
                editText.setText(String.format(Locale.US, "%.1f", value * factor));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void calculateAndDisplayBmi() {
        Double weight = parsePositiveDouble(etWeight, tilWeight,
                R.string.error_empty_weight, R.string.error_invalid_weight);
        Double height = parsePositiveDouble(etHeight, tilHeight,
                R.string.error_empty_height, R.string.error_invalid_height);

        if (weight == null || height == null) {
            return;
        }

        hideKeyboard();

        double bmi;
        double minHealthyWeight;
        double maxHealthyWeight;
        String weightUnit;

        if (isMetric) {
            double heightMeters = height / 100.0;
            bmi = weight / (heightMeters * heightMeters);
            minHealthyWeight = BMI_HEALTHY_MIN * heightMeters * heightMeters;
            maxHealthyWeight = BMI_HEALTHY_MAX * heightMeters * heightMeters;
            weightUnit = getString(R.string.suffix_kg);
        } else {
            bmi = (weight / (height * height)) * 703.0;
            minHealthyWeight = (BMI_HEALTHY_MIN * height * height) / 703.0;
            maxHealthyWeight = (BMI_HEALTHY_MAX * height * height) / 703.0;
            weightUnit = getString(R.string.suffix_lbs);
        }

        renderResult(bmi, minHealthyWeight, maxHealthyWeight, weightUnit);
    }

    private Double parsePositiveDouble(
            TextInputEditText editText,
            TextInputLayout inputLayout,
            int emptyErrorRes,
            int invalidErrorRes
    ) {
        String raw = editText.getText() != null ? editText.getText().toString().trim() : "";
        if (raw.isEmpty()) {
            inputLayout.setError(getString(emptyErrorRes));
            return null;
        }
        try {
            double value = Double.parseDouble(raw);
            if (value <= 0) {
                inputLayout.setError(getString(invalidErrorRes));
                return null;
            }
            inputLayout.setError(null);
            return value;
        } catch (NumberFormatException e) {
            inputLayout.setError(getString(invalidErrorRes));
            return null;
        }
    }

    private void renderResult(double bmi, double minHealthy, double maxHealthy, String unit) {
        tvBmiValue.setText(String.format(Locale.US, "%.1f", bmi));
        tvHealthyRange.setText(String.format(
                Locale.US,
                getString(R.string.healthy_range_format),
                minHealthy,
                maxHealthy,
                unit
        ));

        int categoryRes;
        int adviceRes;
        int textColorRes;
        int badgeBgColorRes;

        if (bmi < 18.5) {
            categoryRes = R.string.category_underweight;
            adviceRes = R.string.advice_underweight;
            textColorRes = R.color.bmi_underweight;
            badgeBgColorRes = R.color.bmi_underweight_bg;
        } else if (bmi < 25.0) {
            categoryRes = R.string.category_normal;
            adviceRes = R.string.advice_normal;
            textColorRes = R.color.bmi_normal;
            badgeBgColorRes = R.color.bmi_normal_bg;
        } else if (bmi < 30.0) {
            categoryRes = R.string.category_overweight;
            adviceRes = R.string.advice_overweight;
            textColorRes = R.color.bmi_overweight;
            badgeBgColorRes = R.color.bmi_overweight_bg;
        } else {
            categoryRes = R.string.category_obese;
            adviceRes = R.string.advice_obese;
            textColorRes = R.color.bmi_obese;
            badgeBgColorRes = R.color.bmi_obese_bg;
        }

        int textColor = ContextCompat.getColor(this, textColorRes);
        int badgeBgColor = ContextCompat.getColor(this, badgeBgColorRes);

        tvBmiCategory.setText(categoryRes);
        tvBmiCategory.setTextColor(textColor);
        cardCategoryBadge.setCardBackgroundColor(badgeBgColor);
        tvBmiAdvice.setText(adviceRes);

        float rawBias = ((float) bmi - SCALE_BMI_MIN) / SCALE_BMI_SPAN;
        float clampedBias = Math.max(0.02f, Math.min(0.98f, rawBias));
        ConstraintLayout.LayoutParams params =
                (ConstraintLayout.LayoutParams) viewBmiIndicator.getLayoutParams();
        params.horizontalBias = clampedBias;
        viewBmiIndicator.setLayoutParams(params);

        if (cardResult.getVisibility() != View.VISIBLE) {
            cardResult.setAlpha(0f);
            cardResult.setVisibility(View.VISIBLE);
            cardResult.animate().alpha(1f).setDuration(250).start();
        }
    }

    private void resetForm() {
        etWeight.setText("");
        etHeight.setText("");
        tilWeight.setError(null);
        tilHeight.setError(null);
        cardResult.setVisibility(View.GONE);
        etWeight.requestFocus();
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }
}
