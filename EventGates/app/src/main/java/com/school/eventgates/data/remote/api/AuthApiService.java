package com.school.eventgates.data.remote.api;

import com.school.eventgates.data.remote.dto.LoginRequest;
import com.school.eventgates.data.remote.dto.LoginResponse;
import com.school.eventgates.data.remote.dto.SignupRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Header;

public interface AuthApiService {
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/signup")
    Call<LoginResponse> signup(@Body SignupRequest request);

    @GET("auth/me")
    Call<LoginResponse> me(@Header("Authorization") String authHeader);

    @POST("auth/logout")
    Call<Void> logout(@Header("Authorization") String authHeader);
}
