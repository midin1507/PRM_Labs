package com.example.lab8;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        CardView cardEx1 = findViewById(R.id.cardEx1);
        CardView cardEx2 = findViewById(R.id.cardEx2);
        CardView cardEx3 = findViewById(R.id.cardEx3);

        cardEx1.setOnClickListener(v ->
                startActivity(new Intent(this, Exercise1Activity.class)));

        cardEx2.setOnClickListener(v ->
                startActivity(new Intent(this, Exercise2Activity.class)));

        cardEx3.setOnClickListener(v ->
                startActivity(new Intent(this, Exercise3Activity.class)));
    }
}