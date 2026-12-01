package com.example.indiv_assg_cdcs2405c_mirna;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    TextView textMonth, textUnits, textTotal, textRebatePct, textRebateAmt, textFinal;
    Button buttonEdit, buttonDelete, buttonBack;

    DataHelper dbHelper;
    long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bill);

        // title bar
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
        billId = getIntent().getLongExtra("id", -1);

        textMonth = findViewById(R.id.textViewMonth);
        textUnits = findViewById(R.id.textViewUnits);
        textTotal = findViewById(R.id.textViewTotal);
        textRebatePct = findViewById(R.id.textViewRebatePct);
        textRebateAmt = findViewById(R.id.textViewRebateAmt);
        textFinal = findViewById(R.id.textViewFinal);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBack = findViewById(R.id.buttonBack);

        buttonEdit.setOnClickListener(v -> {
            Intent i = new Intent(ViewBillActivity.this, BillFormActivity.class);
            i.putExtra("id", billId);
            startActivity(i);
        });

        buttonDelete.setOnClickListener(v ->
                new AlertDialog.Builder(ViewBillActivity.this)
                        .setTitle("Delete bill")
                        .setMessage("Are you sure you want to delete this bill?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dbHelper.deleteBill(billId);
                            Toast.makeText(getApplicationContext(),
                                    "Bill Successfully Removed", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        buttonBack.setOnClickListener(v -> finish());
    }

    // reload after coming back from Edit
    @Override
    protected void onResume() {
        super.onResume();
        loadBill();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadBill() {
        Cursor c = dbHelper.getBill(billId);
        if (c.moveToFirst()) {
            textMonth.setText(c.getString(1));
            textUnits.setText(String.format(Locale.US, "%.1f kWh", c.getDouble(2)));
            textRebatePct.setText(c.getInt(3) + "%");
            textTotal.setText(String.format(Locale.US, "RM %.2f", c.getDouble(4)));
            textRebateAmt.setText(String.format(Locale.US, "RM %.2f", c.getDouble(5)));
            textFinal.setText(String.format(Locale.US, "RM %.2f", c.getDouble(6)));
        }
        c.close();
    }
}
