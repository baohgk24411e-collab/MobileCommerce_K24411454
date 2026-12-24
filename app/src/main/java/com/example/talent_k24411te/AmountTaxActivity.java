package com.example.talent_k24411te;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class AmountTaxActivity extends AppCompatActivity {

    // Mức giảm trừ gia cảnh năm 2026 (đơn vị: triệu đồng/tháng)
    private static final double PERSONAL_DEDUCTION = 15.5;
    private static final double DEPENDENT_DEDUCTION = 6.2;

    // Tỷ lệ đóng bảo hiểm bắt buộc của người lao động
    private static final double BHXH_RATE = 0.08;
    private static final double BHYT_RATE = 0.015;
    private static final double BHTN_RATE = 0.01;

    // Trần đóng bảo hiểm năm 2026 (triệu đồng/tháng):
    // - BHXH & BHYT: 20 x lương cơ sở 2.53 triệu (từ 01/07/2026) = 50.6 triệu
    // - BHTN: 20 x lương tối thiểu vùng I (5.31 triệu theo NĐ 293/2025/NĐ-CP) = 106.2 triệu
    private static final double BHXH_BHYT_CAP = 50.6;
    private static final double BHTN_CAP = 106.2;

    EditText edtSalary;
    EditText edtDependents;
    TextView txtNextSalary;
    TextView txtAmountTax;
    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void addViews() {
        edtSalary = findViewById(R.id.edtSalary);
        edtDependents = findViewById(R.id.edtDependents);
        txtNextSalary = findViewById(R.id.txtNetSalary);
        txtAmountTax = findViewById(R.id.txtTaxAmount);
        btnClose=findViewById(R.id.btnClose);
    }

    public void doTaxSimple(View view) {
        double salary = parseDoubleOrZero(edtSalary.getText().toString());
        double tax = getAmountTaxSimple(salary);
        double netSalary = salary - tax;
        txtAmountTax.setText(formatAmount(tax));
        txtNextSalary.setText(formatAmount(netSalary));
    }

    public void addEvents() {
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processCloseActivity();
            }
        });
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.str_say_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog=builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    /**
     * Tính thuế TNCN đầy đủ (Tax Full Topping) theo luật Việt Nam năm 2026 (đơn vị: triệu đồng/tháng):
     * - Trừ bảo hiểm bắt buộc người lao động: BHXH 8%, BHYT 1.5% (trần 50.6 triệu), BHTN 1% (trần 106.2 triệu Vùng I)
     * - Trừ giảm trừ gia cảnh bản thân: 15.5 triệu/tháng
     * - Trừ giảm trừ người phụ thuộc: 6.2 triệu/người/tháng
     * - Thu nhập tính thuế = max(0, Lương Gross - Bảo hiểm - Giảm trừ gia cảnh)
     * - Thuế TNCN = tính lũy tiến 5 bậc trên thu nhập tính thuế
     * - Lương Net = Lương Gross - Bảo hiểm - Thuế TNCN
     */
    public void doTaxFullTopping(View view) {
        double salary = parseDoubleOrZero(edtSalary.getText().toString());
        int dependents = Math.max(0, parseIntOrZero(edtDependents.getText().toString()));

        double insurance = calculateMandatoryInsurance(salary);
        double familyDeduction = PERSONAL_DEDUCTION + dependents * DEPENDENT_DEDUCTION;
        double taxableIncome = Math.max(0, salary - insurance - familyDeduction);

        double tax = getAmountTaxSimple(taxableIncome);
        double netSalary = Math.max(0, salary - insurance - tax);

        txtAmountTax.setText(formatAmount(tax));
        txtNextSalary.setText(formatAmount(netSalary));
    }

    private double calculateMandatoryInsurance(double salary) {
        if (salary <= 0) {
            return 0;
        }
        double bhxhBhytBase = Math.min(salary, BHXH_BHYT_CAP);
        double bhtnBase = Math.min(salary, BHTN_CAP);
        return bhxhBhytBase * (BHXH_RATE + BHYT_RATE) + bhtnBase * BHTN_RATE;
    }

    /**
     * Tính thuế TNCN lũy tiến từng phần theo biểu thuế 5 bậc mới nhất năm 2026 của Việt Nam
     * (đơn vị: triệu đồng/tháng, chưa trừ giảm trừ gia cảnh và bảo hiểm):
     * - Bậc 1: Đến 10 triệu -> 5%
     * - Bậc 2: Trên 10 đến 30 triệu -> 10%
     * - Bậc 3: Trên 30 đến 60 triệu -> 20%
     * - Bậc 4: Trên 60 đến 100 triệu -> 30%
     * - Bậc 5: Trên 100 triệu -> 35%
     */
    double getAmountTaxSimple(double salary) {
        if (salary <= 0) {
            return 0;
        }
        if (salary <= 10) {
            return salary * 0.05;
        } else if (salary <= 30) {
            return 10 * 0.05 + (salary - 10) * 0.10;
        } else if (salary <= 60) {
            return 10 * 0.05 + 20 * 0.10 + (salary - 30) * 0.20;
        } else if (salary <= 100) {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + (salary - 60) * 0.30;
        } else {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + 40 * 0.30 + (salary - 100) * 0.35;
        }
    }

    private double parseDoubleOrZero(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseIntOrZero(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
