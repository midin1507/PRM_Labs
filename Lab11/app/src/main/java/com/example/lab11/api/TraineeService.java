package com.example.lab11.api;

import com.example.lab11.model.Trainee;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TraineeService {

    @GET("Nhanvien")
    Call<List<Trainee>> getAllTrainees();

    @GET("Nhanvien/{id}")
    Call<Trainee> getTraineeById(@Path("id") String id);

    @POST("Nhanvien")
    Call<Trainee> createTrainee(@Body Trainee trainee);

    @PUT("Nhanvien/{id}")
    Call<Trainee> updateTrainee(@Path("id") String id, @Body Trainee trainee);

    @DELETE("Nhanvien/{id}")
    Call<Trainee> deleteTrainee(@Path("id") String id);
}

