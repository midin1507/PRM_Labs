package com.example.lab11.api;

import com.example.lab11.model.Trainee;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TraineeRepository {

    private final TraineeService traineeService;

    public TraineeRepository() {
        traineeService = RetrofitClient.getInstance().getTraineeService();
    }

    public interface TraineeCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    public void getAllTrainees(TraineeCallback<List<Trainee>> callback) {
        traineeService.getAllTrainees().enqueue(new Callback<List<Trainee>>() {
            @Override
            public void onResponse(Call<List<Trainee>> call, Response<List<Trainee>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Trainee>> call, Throwable t) {
                callback.onFailure(t.getMessage());
            }
        });
    }

    public void createTrainee(Trainee trainee, TraineeCallback<Trainee> callback) {
        traineeService.createTrainee(trainee).enqueue(new Callback<Trainee>() {
            @Override
            public void onResponse(Call<Trainee> call, Response<Trainee> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Trainee> call, Throwable t) {
                callback.onFailure(t.getMessage());
            }
        });
    }

    public void updateTrainee(String id, Trainee trainee, TraineeCallback<Trainee> callback) {
        traineeService.updateTrainee(id, trainee).enqueue(new Callback<Trainee>() {
            @Override
            public void onResponse(Call<Trainee> call, Response<Trainee> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Trainee> call, Throwable t) {
                callback.onFailure(t.getMessage());
            }
        });
    }

    public void deleteTrainee(String id, TraineeCallback<Trainee> callback) {
        traineeService.deleteTrainee(id).enqueue(new Callback<Trainee>() {
            @Override
            public void onResponse(Call<Trainee> call, Response<Trainee> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Trainee> call, Throwable t) {
                callback.onFailure(t.getMessage());
            }
        });
    }
}

