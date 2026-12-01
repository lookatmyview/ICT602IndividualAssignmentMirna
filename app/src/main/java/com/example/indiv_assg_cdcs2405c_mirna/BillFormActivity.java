package com.example.indiv_assg_cdcs2405c_mirna;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class BillFormActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textRebatePct, textTotal, textRebate, textFinal;
    Button buttonCalculate, buttonSave, buttonBack;

    DataHelper dbHelper;
    long editId = -1;

    // latest calculated values
    double total, rebateAmt, finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_form);

        // title bar = Toolbar in the layout; keep it clear of the status / navigation bars
        setSupportActionBar(findViewById(R.id.toolbar));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            findViewById(R.id.toolbar).setPadding(0, bars.top, 0, 0);
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebatePct = findViewById(R.id.textRebatePct);
        textTotal = findViewById(R.id.textTotal);
        textRebate = findViewById(R.id.textRebate);
        textFinal = findViewById(R.id.textFinal);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonBack = findViewById(R.id.buttonBack);

        // slider for rebate %
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebatePct.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // edit bill
        editId = getIntent().getLongExtra("id", -1);
        if (editId != -1) {
            setTitle("Edit Bill");
            loadBill();
        }

        buttonCalculate.setOnClickListener(v -> calculate());
        buttonSave.setOnClickListener(v -> saveBill());
        buttonBack.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // edit bill -- prefill the form with the saved info
    private void loadBill() {
        Cursor c = dbHelper.getBill(editId);
        if (c.moveToFirst()) {
            String month = c.getString(1);
            String[] months = getResources().getStringArray(R.array.months);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
            editTextUnits.setText(String.valueOf(c.getDouble(2)));
            seekBarRebate.setProgress(c.getInt(3));
            calculate();
        }
        c.close();
    }

    // Block rates (RM per kWh)
    private double calculateCharges(double u) {
        if (u <= 200) {
            return u * 0.218;
        } else if (u <= 300) {
            return 200 * 0.218 + (u - 200) * 0.334;
        } else if (u <= 600) {
            return 200 * 0.218 + 100 * 0.334 + (u - 300) * 0.516;
        } else {
            return 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (u - 600) * 0.546;
        }
    }

    // validates input, calculates and shows the result on this same page
    private boolean calculate() {
        String input = editTextUnits.getText().toString().trim();

        if (input.isEmpty()) {
            editTextUnits.setError("Please enter the electricity usage (kWh)");
            editTextUnits.requestFocus();
            return false;
        }

        double units;
        try {
            units = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            editTextUnits.setError("Invalid number");
            editTextUnits.requestFocus();
            return false;
        }

        if (units < 1 || units > 1000) {
            editTextUnits.setError("Usage must be between 1 and 1000 kWh");
            editTextUnits.requestFocus();
            return false;
        }

        int rebatePct = seekBarRebate.getProgress(); // 0 - 5

        total = calculateCharges(units);
        rebateAmt = total * rebatePct / 100.0;
        finalCost = total - rebateAmt;

        textTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", total));
        textRebate.setText(String.format(Locale.US, "Rebate: RM %.2f", rebateAmt));
        textFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        return true;
    }

    private void saveBill() {
        if (!calculate()) {
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double units = Double.parseDouble(editTextUnits.getText().toString().trim());
        int rebatePct = seekBarRebate.getProgress();

        if (editId == -1) {
            long newId = dbHelper.insertBill(month, units, rebatePct, total, rebateAmt, finalCost);
            if (newId == -1) {
                Toast.makeText(this, "Error: bill could not be saved", Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, "Bill Successfully Added", Toast.LENGTH_SHORT).show();
        } else {
            int rows = dbHelper.updateBill(editId, month, units, rebatePct, total, rebateAmt, finalCost);
            if (rows == 0) {
                Toast.makeText(this, "Error: bill could not be updated", Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, "Bill Successfully Updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
