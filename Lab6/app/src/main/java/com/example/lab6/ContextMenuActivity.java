package com.example.lab6;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class ContextMenuActivity extends AppCompatActivity {

    private LinearLayout layoutContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_context_menu);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("contextMenu");
        }

        layoutContext = findViewById(R.id.layout_context);
        Button btnChonMau = findViewById(R.id.btn_chon_mau);

        // Register the button for context menu (long click)
        registerForContextMenu(btnChonMau);

        // Open context menu on normal click
        btnChonMau.setOnClickListener(v -> openContextMenu(v));

        // Also open context menu on long click
        btnChonMau.setOnLongClickListener(v -> {
            openContextMenu(v);
            return true;
        });
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.ctx_mau_vang) {
            layoutContext.setBackgroundColor(Color.YELLOW);
            return true;
        } else if (id == R.id.ctx_mau_do) {
            layoutContext.setBackgroundColor(Color.RED);
            return true;
        } else if (id == R.id.ctx_mau_xanh) {
            layoutContext.setBackgroundColor(Color.BLUE);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

