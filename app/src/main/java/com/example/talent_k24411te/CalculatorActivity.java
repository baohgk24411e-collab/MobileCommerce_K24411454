package com.example.talent_k24411te;

import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import net.objecthunter.exp4j.ExpressionBuilder;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

public class CalculatorActivity extends AppCompatActivity {

    private static final String STATE_EXPRESSION = "state_expression";
    private static final String STATE_HISTORY = "state_history";
    private static final String STATE_DISPLAY = "state_display";
    private static final String STATE_JUST_EVALUATED = "state_just_evaluated";
    private static final String STATE_IS_ERROR = "state_is_error";
    private static final String STATE_MEMORY_VALUE = "state_memory_value";
    private static final String STATE_HAS_MEMORY = "state_has_memory";

    private TextView txtFormula;
    private TextView txtExpression;
    private TextView txtMemoryBadge;
    private TextView txtMC;
    private TextView txtMR;
    private TextView txtMPlus;
    private TextView txtMMinus;
    private TextView txtMS;
    private TextView txtM;
    private View btnBack;

    private String currentExpression = "";
    private boolean justEvaluated = false;
    private boolean isError = false;
    private double memoryValue = 0.0;
    private boolean hasMemory = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + dpToPx(14),
                    systemBars.top + dpToPx(10),
                    systemBars.right + dpToPx(14),
                    systemBars.bottom + dpToPx(12)
            );
            return insets;
        });

        addViews();
        addEvents();

        if (savedInstanceState != null) {
            currentExpression = savedInstanceState.getString(STATE_EXPRESSION, "");
            txtExpression.setText(savedInstanceState.getString(STATE_HISTORY, ""));
            txtFormula.setText(savedInstanceState.getString(STATE_DISPLAY, "0"));
            justEvaluated = savedInstanceState.getBoolean(STATE_JUST_EVALUATED, false);
            isError = savedInstanceState.getBoolean(STATE_IS_ERROR, false);
            memoryValue = savedInstanceState.getDouble(STATE_MEMORY_VALUE, 0.0);
            hasMemory = savedInstanceState.getBoolean(STATE_HAS_MEMORY, false);
        } else {
            updateDisplay();
        }
        updateMemoryUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_EXPRESSION, currentExpression);
        outState.putString(STATE_HISTORY, txtExpression.getText().toString());
        outState.putString(STATE_DISPLAY, txtFormula.getText().toString());
        outState.putBoolean(STATE_JUST_EVALUATED, justEvaluated);
        outState.putBoolean(STATE_IS_ERROR, isError);
        outState.putDouble(STATE_MEMORY_VALUE, memoryValue);
        outState.putBoolean(STATE_HAS_MEMORY, hasMemory);
    }

    private void addViews() {
        txtFormula = findViewById(R.id.txtFormula);
        txtExpression = findViewById(R.id.txtExpression);
        txtMemoryBadge = findViewById(R.id.txtMemoryBadge);
        txtMC = findViewById(R.id.txtMC);
        txtMR = findViewById(R.id.txtMR);
        txtMPlus = findViewById(R.id.txtMPlus);
        txtMMinus = findViewById(R.id.txtMMinus);
        txtMS = findViewById(R.id.txtMS);
        txtM = findViewById(R.id.txtM);
        btnBack = findViewById(R.id.btnBack);
    }

    private void addEvents() {
        btnBack.setOnClickListener(v -> finish());
        txtMC.setOnClickListener(v -> {
            performHaptic(v);
            memoryClear();
        });
        txtMR.setOnClickListener(v -> {
            performHaptic(v);
            memoryRecall();
        });
        txtMPlus.setOnClickListener(v -> {
            performHaptic(v);
            memoryAdd();
        });
        txtMMinus.setOnClickListener(v -> {
            performHaptic(v);
            memorySubtract();
        });
        txtMS.setOnClickListener(v -> {
            performHaptic(v);
            memoryStore();
        });
        txtM.setOnClickListener(v -> {
            performHaptic(v);
            showMemoryDialog();
        });
        txtMemoryBadge.setOnClickListener(v -> {
            performHaptic(v);
            showMemoryDialog();
        });
    }

    // region Basic input & editing

    public void input_data(View view) {
        performHaptic(view);
        Button btnClicked = (Button) view;
        String input = btnClicked.getText().toString();

        if (isBinaryOperator(input)) {
            appendOperator(input);
        } else {
            appendDigit(input);
        }
    }

    private void appendDigit(String digit) {
        if (isError || justEvaluated) {
            currentExpression = "";
            txtExpression.setText("");
            isError = false;
            justEvaluated = false;
        }

        // Prevent inserting digits directly after a closing parenthesis like (-5)
        if (currentExpression.endsWith(")")) {
            currentExpression += "×";
        }

        // Replace solitary leading zero in the current operand (e.g., "0" + "5" -> "5", "12+0" + "5" -> "12+5")
        int operandStart = findLastOperandStart(currentExpression);
        String currentOperand = currentExpression.substring(operandStart);
        if (currentOperand.equals("0")) {
            currentExpression = currentExpression.substring(0, operandStart) + digit;
        } else {
            currentExpression += digit;
        }
        updateDisplay();
    }

    private void appendOperator(String op) {
        if (isError) {
            return;
        }

        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
        }

        if (currentExpression.isEmpty()) {
            currentExpression = "0" + op;
        } else if (endsWithOperator(currentExpression)) {
            // Replace previous operator instead of stacking operators
            currentExpression = currentExpression.substring(0, currentExpression.length() - 1) + op;
        } else if (currentExpression.endsWith(",")) {
            currentExpression = currentExpression.substring(0, currentExpression.length() - 1) + op;
        } else {
            currentExpression += op;
        }
        updateDisplay();
    }

    public void inputDecimal(View view) {
        performHaptic(view);
        if (isError || justEvaluated) {
            currentExpression = "0,";
            txtExpression.setText("");
            isError = false;
            justEvaluated = false;
            updateDisplay();
            return;
        }

        if (currentExpression.endsWith(")")) {
            return;
        }

        int operandStart = findLastOperandStart(currentExpression);
        String currentOperand = currentExpression.substring(operandStart);

        if (currentOperand.contains(",")) {
            return;
        }

        if (currentOperand.isEmpty() || currentOperand.equals("(-")) {
            currentExpression += "0,";
        } else {
            currentExpression += ",";
        }
        updateDisplay();
    }

    public void clearData(View view) {
        performHaptic(view);
        resetAll();
    }

    public void clearEntry(View view) {
        performHaptic(view);
        if (isError || justEvaluated || currentExpression.isEmpty()) {
            resetAll();
            return;
        }

        int lastOpIndex = findLastBinaryOperatorIndex(currentExpression);
        if (lastOpIndex == -1) {
            currentExpression = "";
        } else if (lastOpIndex == currentExpression.length() - 1) {
            // Keep operator as-is if there is no entry after it yet
            return;
        } else {
            currentExpression = currentExpression.substring(0, lastOpIndex + 1);
        }
        updateDisplay();
    }

    public void backDel(View view) {
        performHaptic(view);
        if (isError) {
            resetAll();
            return;
        }

        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
        }

        if (currentExpression.isEmpty()) {
            return;
        }

        // Handle wrapped negative operand like 10+(-5) cleanly
        int wrappedStart = findWrappedNegativeStart(currentExpression);
        if (wrappedStart != -1 && currentExpression.endsWith(")")) {
            String inner = currentExpression.substring(wrappedStart + 2, currentExpression.length() - 1);
            if (inner.length() <= 1) {
                currentExpression = currentExpression.substring(0, wrappedStart);
            } else {
                String trimmed = inner.substring(0, inner.length() - 1);
                currentExpression = currentExpression.substring(0, wrappedStart) + "(-" + trimmed + ")";
            }
        } else {
            currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
            if (currentExpression.equals("-") || currentExpression.equals("−")) {
                currentExpression = "";
            }
        }
        updateDisplay();
    }

    // endregion

    // region Evaluation & Scientific operations

    public void equal(View view) {
        performHaptic(view);
        if (isError || currentExpression.isEmpty()) {
            return;
        }

        String exprToEvaluate = sanitizeForEvaluation(currentExpression);
        if (exprToEvaluate.isEmpty()) {
            return;
        }

        try {
            double result = evaluateExpression(exprToEvaluate);
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                showError(R.string.calc_error_divide_by_zero, exprToEvaluate + " =");
                return;
            }
            txtExpression.setText(String.format(Locale.US, "%s =", exprToEvaluate));
            currentExpression = formatResult(result);
            justEvaluated = true;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError(R.string.calc_error_divide_by_zero, exprToEvaluate + " =");
        } catch (Exception e) {
            showError(R.string.calc_error_generic, exprToEvaluate + " =");
        }
    }

    public void onPercent(View view) {
        performHaptic(view);
        if (isError) {
            return;
        }

        String working = currentExpression.isEmpty() ? "0" : currentExpression;
        int opIndex = findLastBinaryOperatorIndex(working);

        if (opIndex > 0 && opIndex < working.length() - 1) {
            String left = sanitizeForEvaluation(working.substring(0, opIndex));
            String op = String.valueOf(working.charAt(opIndex));
            String right = working.substring(opIndex + 1);
            try {
                double leftVal = evaluateExpression(left);
                double rightVal = evaluateExpression(right);
                double percentVal = (op.equals("+") || op.equals("−"))
                        ? leftVal * rightVal / 100.0
                        : rightVal / 100.0;
                if (Double.isNaN(percentVal) || Double.isInfinite(percentVal)) {
                    showError(R.string.calc_error_invalid_input, "");
                    return;
                }
                String formattedPercent = wrapIfNegative(formatResult(percentVal));
                currentExpression = working.substring(0, opIndex + 1) + formattedPercent;
                justEvaluated = false;
                updateDisplay();
            } catch (Exception e) {
                showError(R.string.calc_error_generic, "");
            }
        } else {
            try {
                double val = getCurrentNumericValue();
                double res = val / 100.0;
                if (Double.isNaN(res) || Double.isInfinite(res)) {
                    showError(R.string.calc_error_invalid_input, "");
                    return;
                }
                txtExpression.setText(String.format(Locale.US, "%s%% =", formatResult(val)));
                currentExpression = formatResult(res);
                justEvaluated = true;
                updateDisplay();
            } catch (ArithmeticException e) {
                showError(R.string.calc_error_divide_by_zero, "");
            } catch (Exception e) {
                showError(R.string.calc_error_generic, "");
            }
        }
    }

    public void onReciprocal(View view) {
        performHaptic(view);
        if (isError) {
            return;
        }
        try {
            double val = getCurrentNumericValue();
            String valText = formatResult(val);
            String history = "1/(" + valText + ")";
            if (val == 0.0) {
                showError(R.string.calc_error_divide_by_zero, history);
                return;
            }
            double res = 1.0 / val;
            if (Double.isNaN(res) || Double.isInfinite(res)) {
                showError(R.string.calc_error_divide_by_zero, history);
                return;
            }
            txtExpression.setText(String.format(Locale.US, "%s =", history));
            currentExpression = formatResult(res);
            justEvaluated = true;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError(R.string.calc_error_divide_by_zero, "");
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    public void onSquare(View view) {
        performHaptic(view);
        if (isError) {
            return;
        }
        try {
            double val = getCurrentNumericValue();
            String valText = formatResult(val);
            String history = "sqr(" + valText + ")";
            double res = val * val;
            if (Double.isNaN(res) || Double.isInfinite(res)) {
                showError(R.string.calc_error_invalid_input, history);
                return;
            }
            txtExpression.setText(String.format(Locale.US, "%s =", history));
            currentExpression = formatResult(res);
            justEvaluated = true;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError(R.string.calc_error_divide_by_zero, "");
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    public void onSqrt(View view) {
        performHaptic(view);
        if (isError) {
            return;
        }
        try {
            double val = getCurrentNumericValue();
            String valText = formatResult(val);
            String history = "√(" + valText + ")";
            if (val < 0.0) {
                showError(R.string.calc_error_invalid_input, history);
                return;
            }
            double res = Math.sqrt(val);
            if (Double.isNaN(res) || Double.isInfinite(res)) {
                showError(R.string.calc_error_invalid_input, history);
                return;
            }
            txtExpression.setText(String.format(Locale.US, "%s =", history));
            currentExpression = formatResult(res);
            justEvaluated = true;
            updateDisplay();
        } catch (ArithmeticException e) {
            showError(R.string.calc_error_divide_by_zero, "");
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    public void onToggleSign(View view) {
        performHaptic(view);
        if (isError || currentExpression.isEmpty() || currentExpression.equals("0")) {
            return;
        }

        if (endsWithOperator(currentExpression)) {
            return;
        }

        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
        }

        int lastOpIndex = findLastBinaryOperatorIndex(currentExpression);
        if (lastOpIndex == -1) {
            // Single top-level number
            if (currentExpression.startsWith("-")) {
                currentExpression = currentExpression.substring(1);
            } else if (currentExpression.startsWith("(-") && currentExpression.endsWith(")")) {
                currentExpression = currentExpression.substring(2, currentExpression.length() - 1);
            } else {
                currentExpression = "-" + currentExpression;
            }
        } else {
            String prefix = currentExpression.substring(0, lastOpIndex + 1);
            String operand = currentExpression.substring(lastOpIndex + 1);
            if (operand.isEmpty() || operand.equals("0")) {
                return;
            }
            if (operand.startsWith("(-") && operand.endsWith(")")) {
                currentExpression = prefix + operand.substring(2, operand.length() - 1);
            } else {
                currentExpression = prefix + "(-" + operand + ")";
            }
        }
        updateDisplay();
    }

    // endregion

    // region Memory operations

    private void memoryClear() {
        memoryValue = 0.0;
        hasMemory = false;
        updateMemoryUI();
    }

    private void memoryRecall() {
        if (!hasMemory) {
            return;
        }

        String memText = formatResult(memoryValue);
        if (isError || justEvaluated || currentExpression.isEmpty() || currentExpression.equals("0")) {
            currentExpression = memText;
            txtExpression.setText("");
            isError = false;
            justEvaluated = false;
        } else if (endsWithOperator(currentExpression)) {
            currentExpression += wrapIfNegative(memText);
        } else {
            int lastOpIndex = findLastBinaryOperatorIndex(currentExpression);
            if (lastOpIndex == -1) {
                currentExpression = memText;
            } else {
                currentExpression = currentExpression.substring(0, lastOpIndex + 1)
                        + wrapIfNegative(memText);
            }
        }
        updateDisplay();
    }

    private void memoryAdd() {
        if (isError) {
            return;
        }
        try {
            double val = getCurrentNumericValue();
            memoryValue = hasMemory ? memoryValue + val : val;
            hasMemory = true;
            justEvaluated = true;
            updateMemoryUI();
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    private void memorySubtract() {
        if (isError) {
            return;
        }
        try {
            double val = getCurrentNumericValue();
            memoryValue = hasMemory ? memoryValue - val : -val;
            hasMemory = true;
            justEvaluated = true;
            updateMemoryUI();
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    private void memoryStore() {
        if (isError) {
            return;
        }
        try {
            memoryValue = getCurrentNumericValue();
            hasMemory = true;
            justEvaluated = true;
            updateMemoryUI();
        } catch (Exception e) {
            showError(R.string.calc_error_generic, "");
        }
    }

    private void showMemoryDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.calc_memory_title);

        if (hasMemory) {
            String formatted = formatResult(memoryValue);
            builder.setMessage(getString(R.string.calc_memory_value, formatted))
                    .setPositiveButton(R.string.calc_memory_recall, (d, w) -> memoryRecall())
                    .setNeutralButton(R.string.calc_memory_clear, (d, w) -> memoryClear())
                    .setNegativeButton(R.string.calc_memory_close, (d, w) -> d.dismiss());
        } else {
            builder.setMessage(R.string.calc_memory_empty)
                    .setPositiveButton(R.string.calc_memory_close, (d, w) -> d.dismiss());
        }
        builder.show();
    }

    private void updateMemoryUI() {
        float activeAlpha = hasMemory ? 1.0f : 0.35f;
        int activeColor = ContextCompat.getColor(
                this,
                hasMemory ? R.color.calc_memory_accent : R.color.calc_memory_text
        );

        txtMC.setEnabled(hasMemory);
        txtMC.setAlpha(activeAlpha);
        txtMC.setTextColor(activeColor);

        txtMR.setEnabled(hasMemory);
        txtMR.setAlpha(activeAlpha);
        txtMR.setTextColor(activeColor);

        txtM.setAlpha(hasMemory ? 1.0f : 0.55f);
        txtM.setTextColor(activeColor);

        if (hasMemory) {
            txtMemoryBadge.setText(getString(R.string.calc_memory_badge, formatResult(memoryValue)));
            txtMemoryBadge.setVisibility(View.VISIBLE);
        } else {
            txtMemoryBadge.setVisibility(View.INVISIBLE);
        }
    }

    // endregion

    // region Helpers

    private void resetAll() {
        currentExpression = "";
        txtExpression.setText("");
        justEvaluated = false;
        isError = false;
        updateDisplay();
    }

    private void showError(int messageResId, String historyText) {
        isError = true;
        justEvaluated = false;
        currentExpression = "";
        txtExpression.setText(historyText);
        txtFormula.setText(messageResId);
    }

    private void updateDisplay() {
        txtFormula.setText(currentExpression.isEmpty() ? "0" : currentExpression);
    }

    private double getCurrentNumericValue() {
        if (currentExpression.isEmpty()) {
            return 0.0;
        }
        String sanitized = sanitizeForEvaluation(currentExpression);
        if (sanitized.isEmpty()) {
            return 0.0;
        }
        return evaluateExpression(sanitized);
    }

    private double evaluateExpression(String displayExpression) {
        String normalized = displayExpression
                .replace("×", "*")
                .replace("x", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace(",", ".");
        return new ExpressionBuilder(normalized).build().evaluate();
    }

    private String sanitizeForEvaluation(String expr) {
        String result = expr.trim();
        while (!result.isEmpty() && (endsWithOperator(result) || result.endsWith(","))) {
            result = result.substring(0, result.length() - 1);
        }
        int openCount = 0;
        for (int i = 0; i < result.length(); i++) {
            char c = result.charAt(i);
            if (c == '(') openCount++;
            else if (c == ')') openCount--;
        }
        StringBuilder sb = new StringBuilder(result);
        while (openCount > 0) {
            sb.append(')');
            openCount--;
        }
        return sb.toString();
    }

    private String formatResult(double value) {
        if (value == 0.0) {
            return "0";
        }
        double abs = Math.abs(value);
        if (abs >= 1e12 || abs < 1e-9) {
            BigDecimal bd = BigDecimal.valueOf(value)
                    .round(new MathContext(8, RoundingMode.HALF_UP))
                    .stripTrailingZeros();
            return bd.toString().replace('.', ',');
        }
        BigDecimal bd = BigDecimal.valueOf(value)
                .round(new MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros();
        return bd.toPlainString().replace('.', ',');
    }

    private String wrapIfNegative(String formatted) {
        if (formatted.startsWith("-")) {
            return "(" + formatted + ")";
        }
        return formatted;
    }

    private boolean isBinaryOperator(String token) {
        return token.equals("+") || token.equals("−") || token.equals("-")
                || token.equals("×") || token.equals("x") || token.equals("÷");
    }

    private boolean isOperatorChar(char c) {
        return c == '+' || c == '−' || c == '×' || c == '÷';
    }

    private boolean endsWithOperator(String expr) {
        return !expr.isEmpty() && isOperatorChar(expr.charAt(expr.length() - 1));
    }

    private int findLastBinaryOperatorIndex(String expr) {
        int depth = 0;
        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') {
                depth++;
            } else if (c == '(') {
                depth--;
            } else if (depth == 0 && isOperatorChar(c)) {
                return i;
            }
        }
        return -1;
    }

    private int findLastOperandStart(String expr) {
        int lastOp = findLastBinaryOperatorIndex(expr);
        return lastOp + 1;
    }

    private int findWrappedNegativeStart(String expr) {
        int depth = 0;
        for (int i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') {
                depth++;
            } else if (c == '(') {
                depth--;
                if (depth == 0) {
                    if (i + 1 < expr.length() && expr.charAt(i + 1) == '-') {
                        return i;
                    }
                    return -1;
                }
            }
        }
        return -1;
    }

    private void performHaptic(View view) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // endregion
}
