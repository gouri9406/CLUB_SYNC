package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BillPassingAdvisoryActivity extends AppCompatActivity {
    private EditText etVendor, etDate;
    private EditText[] amtFields = new EditText[10];
    private TextView tvTotalAmt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_passing_advisory);

        etVendor = findViewById(R.id.etVendor);
        etDate = findViewById(R.id.etDate);
        tvTotalAmt = findViewById(R.id.tvTotalAmt);

        // Initialize 10 amount fields and add TextWatcher
        for (int i = 0; i < 10; i++) {
            int resId = getResources().getIdentifier("etAmt" + (i + 1), "id", getPackageName());
            amtFields[i] = findViewById(resId);
            
            if (amtFields[i] != null) {
                amtFields[i].addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        calculateTotal();
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
            }
        }

        // Back button - adding null check to prevent crash if ID is missing
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Submit Bill button
        View btnSubmit = findViewById(R.id.btnSubmitBill);
        if (btnSubmit != null) {
            btnSubmit.setOnClickListener(v -> {
                if (etVendor == null || etDate == null || tvTotalAmt == null) return;

                String vendor = etVendor.getText().toString();
                String date = etDate.getText().toString();
                String totalStr = tvTotalAmt.getText().toString().replace("₹ ", "").trim();
                
                if (vendor.isEmpty() || date.isEmpty() || totalStr.equals("0.00") || totalStr.isEmpty()) {
                    Toast.makeText(BillPassingAdvisoryActivity.this, "Please fill in Vendor, Date, and at least one Bill Amount", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Send data back to MainActivity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("title", vendor);
                resultIntent.putExtra("amount", totalStr);
                resultIntent.putExtra("date", date);
                
                setResult(RESULT_OK, resultIntent);
                Toast.makeText(BillPassingAdvisoryActivity.this, "Bill submitted successfully!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    private void calculateTotal() {
        if (tvTotalAmt == null) return;
        
        double total = 0;
        for (EditText field : amtFields) {
            if (field != null) {
                String val = field.getText().toString();
                if (!val.isEmpty()) {
                    try {
                        total += Double.parseDouble(val);
                    } catch (NumberFormatException e) {
                        // Ignore invalid numbers
                    }
                }
            }
        }
        tvTotalAmt.setText(String.format("₹ %.2f", total));
    }
}