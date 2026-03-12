package com.example.lab11;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab11.api.TraineeRepository;
import com.example.lab11.model.Trainee;

import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private ListView lvTrainees;
    private TextView tvCount;
    private LinearLayout fabAdd;

    private TraineeAdapter adapter;
    private List<Trainee> traineeList = new ArrayList<>();
    private TraineeRepository repository;

    private final ActivityResultLauncher<Intent> addEditLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadAllTrainees();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvTrainees = findViewById(R.id.lvTrainees);
        tvCount    = findViewById(R.id.tvCount);
        fabAdd     = findViewById(R.id.fabAdd);

        repository = new TraineeRepository();
        adapter    = new TraineeAdapter(this, traineeList);
        lvTrainees.setAdapter(adapter);

        // Click item -> open edit screen
        lvTrainees.setOnItemClickListener((parent, view, position, id) -> {
            Trainee selected = traineeList.get(position);
            Intent intent = new Intent(this, AddEditTraineeActivity.class);
            intent.putExtra(AddEditTraineeActivity.EXTRA_MODE, AddEditTraineeActivity.MODE_EDIT);
            intent.putExtra(AddEditTraineeActivity.EXTRA_TRAINEE_ID,     selected.getId());
            intent.putExtra(AddEditTraineeActivity.EXTRA_TRAINEE_NAME,   selected.getName());
            intent.putExtra(AddEditTraineeActivity.EXTRA_TRAINEE_EMAIL,  selected.getEmail());
            intent.putExtra(AddEditTraineeActivity.EXTRA_TRAINEE_PHONE,  selected.getPhone());
            intent.putExtra(AddEditTraineeActivity.EXTRA_TRAINEE_GENDER, selected.getGender());
            addEditLauncher.launch(intent);
        });

        // FAB -> open add screen
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTraineeActivity.class);
            intent.putExtra(AddEditTraineeActivity.EXTRA_MODE, AddEditTraineeActivity.MODE_ADD);
            addEditLauncher.launch(intent);
        });

        loadAllTrainees();
    }

    private void loadAllTrainees() {
        repository.getAllTrainees(new TraineeRepository.TraineeCallback<List<Trainee>>() {
            @Override
            public void onSuccess(List<Trainee> result) {
                runOnUiThread(() -> {
                    traineeList.clear();
                    traineeList.addAll(result);
                    adapter.notifyDataSetChanged();
                    tvCount.setText(result.size() + " học viên");
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this,
                                "Không thể tải dữ liệu: " + errorMessage, Toast.LENGTH_SHORT).show());
            }
        });
    }
}