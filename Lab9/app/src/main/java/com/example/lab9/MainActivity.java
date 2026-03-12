package com.example.lab9;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Database database;
    RecyclerView recyclerViewCongViec;
    ArrayList<CongViec> arrayCongViec;
    CongViecAdapter adapter;
    FloatingActionButton fabThemCongViec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup RecyclerView
        recyclerViewCongViec = findViewById(R.id.recyclerViewCongViec);
        arrayCongViec = new ArrayList<>();
        adapter = new CongViecAdapter(this, arrayCongViec);
        recyclerViewCongViec.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewCongViec.setAdapter(adapter);

        // FAB
        fabThemCongViec = findViewById(R.id.fabThemCongViec);
        fabThemCongViec.setOnClickListener(v -> DialogThem());

        // Setup database
        database = new Database(this, "GhiChu.sqlite", null, 1);
        database.QueryData("Create table if not exists CongViec(id Integer Primary Key Autoincrement," +
                "TenCV nvarchar(200))");

        // Insert sample data if empty
        Cursor checkCursor = database.GetData("Select * from CongViec");
        if (!checkCursor.moveToFirst()) {
            database.QueryData("Insert into CongViec values(null, 'Project Android')");
            database.QueryData("Insert into CongViec values(null, 'Design app')");
        }
        checkCursor.close();

        GetDataCongViec();
    }

    private void GetDataCongViec() {
        arrayCongViec.clear();
        Cursor dataCongViec = database.GetData("Select * from CongViec");
        while (dataCongViec.moveToNext()) {
            int id = dataCongViec.getInt(0);
            String ten = dataCongViec.getString(1);
            arrayCongViec.add(new CongViec(id, ten));
        }
        dataCongViec.close();
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.add_congviec, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menuAdd) {
            DialogThem();
        }
        return super.onOptionsItemSelected(item);
    }

    private void DialogThem() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_them_cong_viec, null);
        TextInputEditText edtTenCV = view.findViewById(R.id.edtTenCV);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm công việc mới")
                .setView(view)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String tenCV = edtTenCV.getText() != null
                            ? edtTenCV.getText().toString().trim() : "";
                    if (!tenCV.isEmpty()) {
                        database.QueryData("Insert into CongViec values(null, '" + tenCV + "')");
                        GetDataCongViec();
                        Toast.makeText(this, "✓ Thêm thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Tên công việc không được trống!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
