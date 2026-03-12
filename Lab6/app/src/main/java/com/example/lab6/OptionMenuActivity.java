package com.example.lab6;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class OptionMenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_option_menu);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Menu");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.menu_share) {
            Toast.makeText(this, "Bạn đã chọn item Share", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_search) {
            Toast.makeText(this, "Bạn đã chọn item Search", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_email) {
            Toast.makeText(this, "Bạn đã chọn item Email", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_phone) {
            Toast.makeText(this, "Bạn đã chọn item Phone", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}

