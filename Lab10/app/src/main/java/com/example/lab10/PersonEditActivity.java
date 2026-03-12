package com.example.lab10;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

public class PersonEditActivity extends AppCompatActivity {

    private TextInputEditText etFirstName, etLastName;
    private AppDatabase db;
    private int personId = -1;
    private Person existingPerson = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person_edit);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = AppDatabase.getDatabase(this);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        Button btnSave = findViewById(R.id.btnSave);

        // Check if editing an existing person
        if (getIntent().hasExtra(Constants.UPDATE_Person_Id)) {
            personId = getIntent().getIntExtra(Constants.UPDATE_Person_Id, -1);
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(R.string.title_edit_person);
            loadPerson(personId);
        } else {
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle(R.string.title_add_person);
        }

        btnSave.setOnClickListener(v -> savePerson());
    }

    private void loadPerson(int id) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            existingPerson = db.personDao().loadPersonById(id);
            runOnUiThread(() -> {
                if (existingPerson != null) {
                    etFirstName.setText(existingPerson.getFirstName());
                    etLastName.setText(existingPerson.getLastName());
                }
            });
        });
    }

    private void savePerson() {
        String firstName = etFirstName.getText() != null ? etFirstName.getText().toString().trim() : "";
        String lastName = etLastName.getText() != null ? etLastName.getText().toString().trim() : "";

        if (TextUtils.isEmpty(firstName) || TextUtils.isEmpty(lastName)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        AppExecutors.getInstance().diskIO().execute(() -> {
            if (personId == -1) {
                // Insert new
                db.personDao().insert(new Person(firstName, lastName));
            } else {
                // Update existing
                if (existingPerson != null) {
                    existingPerson.setFirstName(firstName);
                    existingPerson.setLastName(lastName);
                    db.personDao().update(existingPerson);
                }
            }
            runOnUiThread(() -> {
                Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
