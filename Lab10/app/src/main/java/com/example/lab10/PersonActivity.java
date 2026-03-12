package com.example.lab10;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class PersonActivity extends AppCompatActivity implements PersonAdapter.OnPersonClickListener {

    private PersonAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = AppDatabase.getDatabase(this);

        RecyclerView rvPerson = findViewById(R.id.rvPerson);
        adapter = new PersonAdapter(this);
        rvPerson.setLayoutManager(new LinearLayoutManager(this));
        rvPerson.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, PersonEditActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPersons();
    }

    private void loadPersons() {
        AppExecutors.getInstance().diskIO().execute(() -> {
            java.util.List<Person> persons = db.personDao().loadAllPersons();
            runOnUiThread(() -> adapter.setPersons(persons));
        });
    }

    @Override
    public void onPersonClick(Person person) {
        Intent intent = new Intent(this, PersonEditActivity.class);
        intent.putExtra(Constants.UPDATE_Person_Id, person.getUid());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Person person) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            db.personDao().delete(person);
            runOnUiThread(this::loadPersons);
        });
    }
}
