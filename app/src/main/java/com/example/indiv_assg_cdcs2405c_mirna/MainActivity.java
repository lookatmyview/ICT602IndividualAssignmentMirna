package com.example.indiv_assg_cdcs2405c_mirna;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    TextView textEmpty;
    FloatingActionButton fab;
    ImageButton btnNavAbout, btnNavList;

    DataHelper dbHelper;

    ArrayList<Long> ids = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // title bar
        setSupportActionBar(findViewById(R.id.toolbar));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            findViewById(R.id.toolbar).setPadding(0, bars.top, 0, 0);
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        listView = findViewById(R.id.listView1);
        textEmpty = findViewById(R.id.textEmpty);
        fab = findViewById(R.id.fab);
        btnNavAbout = findViewById(R.id.btnNavAbout);
        btnNavList = findViewById(R.id.btnNavList);

        listView.setEmptyView(textEmpty);

        // navigate to New Bill page
        fab.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, BillFormActivity.class)));

        // navigate to bill detail page
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(MainActivity.this, ViewBillActivity.class);
            i.putExtra("id", ids.get(position));
            startActivity(i);
        });

        // bottom bar
        btnNavAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
        btnNavList.setOnClickListener(v -> refreshList()); // already on list page
    }

    // refresh page with new info after add / edit / delete
    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    public void refreshList() {
        Cursor cursor = dbHelper.getAllBills();
        List<Map<String, String>> data = new ArrayList<>();
        ids.clear();

        while (cursor.moveToNext()) {
            ids.add(cursor.getLong(0));
            Map<String, String> row = new HashMap<>();
            row.put("month", cursor.getString(1));
            row.put("final", String.format(Locale.US, "RM %.2f", cursor.getDouble(6)));
            data.add(row);
        }
        cursor.close();

        // to display Month and Final cost in list
        SimpleAdapter adapter = new SimpleAdapter(this, data,
                R.layout.list_item_bill,
                new String[]{"month", "final"},
                new int[]{R.id.textItemMonth, R.id.textItemCost});
        listView.setAdapter(adapter);
    }
}
