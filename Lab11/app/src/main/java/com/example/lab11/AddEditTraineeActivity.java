package com.example.lab11;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab11.api.TraineeRepository;
import com.example.lab11.model.Trainee;

public class AddEditTraineeActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_TRAINEE_ID = "trainee_id";
    public static final String EXTRA_TRAINEE_NAME = "trainee_name";
    public static final String EXTRA_TRAINEE_EMAIL = "trainee_email";
    public static final String EXTRA_TRAINEE_PHONE = "trainee_phone";
    public static final String EXTRA_TRAINEE_GENDER = "trainee_gender";

    public static final String MODE_ADD = "add";
    public static final String MODE_EDIT = "edit";

    private EditText etName, etEmail, etPhone, etGender;
    private Button btnSave, btnDelete;
    private ImageButton btnBack;
    private TextView tvTitle, tvSubtitle;

    private TraineeRepository repository;
    private String mode;
    private String traineeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_trainee);

        etName   = findViewById(R.id.etName);
        etEmail  = findViewById(R.id.etEmail);
        etPhone  = findViewById(R.id.etPhone);
        etGender = findViewById(R.id.etGender);
        btnSave  = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack  = findViewById(R.id.btnBack);
        tvTitle  = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);

        repository = new TraineeRepository();

        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (mode == null) mode = MODE_ADD;

        if (MODE_EDIT.equals(mode)) {
            traineeId = getIntent().getStringExtra(EXTRA_TRAINEE_ID);
            etName.setText(getIntent().getStringExtra(EXTRA_TRAINEE_NAME));
            etEmail.setText(getIntent().getStringExtra(EXTRA_TRAINEE_EMAIL));
            etPhone.setText(getIntent().getStringExtra(EXTRA_TRAINEE_PHONE));
            etGender.setText(getIntent().getStringExtra(EXTRA_TRAINEE_GENDER));
            tvTitle.setText("Sửa học viên");
            tvSubtitle.setText("Cập nhật thông tin học viên");
            btnSave.setText("Cập nhật");
            btnDelete.setVisibility(View.VISIBLE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name   = etName.getText().toString().trim();
            String email  = etEmail.getText().toString().trim();
            String phone  = etPhone.getText().toString().trim();
            String gender = etGender.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            Trainee trainee = new Trainee(name, email, phone, gender);

            if (MODE_ADD.equals(mode)) {
                repository.createTrainee(trainee, new TraineeRepository.TraineeCallback<Trainee>() {
                    @Override
                    public void onSuccess(Trainee result) {
                        runOnUiThread(() -> {
                            Toast.makeText(AddEditTraineeActivity.this,
                                    "Đã thêm: " + result.getName(), Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        runOnUiThread(() ->
                                Toast.makeText(AddEditTraineeActivity.this,
                                        "Lỗi: " + errorMessage, Toast.LENGTH_SHORT).show());
                    }
                });
            } else {
                repository.updateTrainee(traineeId, trainee, new TraineeRepository.TraineeCallback<Trainee>() {
                    @Override
                    public void onSuccess(Trainee result) {
                        runOnUiThread(() -> {
                            Toast.makeText(AddEditTraineeActivity.this,
                                    "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        runOnUiThread(() ->
                                Toast.makeText(AddEditTraineeActivity.this,
                                        "Lỗi: " + errorMessage, Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa học viên này?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        repository.deleteTrainee(traineeId, new TraineeRepository.TraineeCallback<Trainee>() {
                            @Override
                            public void onSuccess(Trainee result) {
                                runOnUiThread(() -> {
                                    Toast.makeText(AddEditTraineeActivity.this,
                                            "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                                    setResult(RESULT_OK);
                                    finish();
                                });
                            }

                            @Override
                            public void onFailure(String errorMessage) {
                                runOnUiThread(() ->
                                        Toast.makeText(AddEditTraineeActivity.this,
                                                "Lỗi: " + errorMessage, Toast.LENGTH_SHORT).show());
                            }
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }
}
