package com.school.eventgates.data.remote.api;

import com.school.eventgates.data.remote.dto.RegistrationDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Backend API contract for registrations.
 * Ready to connect once the server is deployed.
 */
public interface RegistrationApiService {
    @GET("registrations/event/{eventId}")
    Call<List<RegistrationDto>> getByEvent(@Path("eventId") String eventId);

    @GET("registrations/user/{userId}")
    Call<List<RegistrationDto>> getByUser(@Path("userId") String userId);

    @POST("registrations")
    Call<RegistrationDto> register(@Body RegistrationDto registration);

    @PUT("registrations/{id}/checkin")
    Call<RegistrationDto> checkIn(@Path("id") String registrationId);

    @DELETE("registrations/event/{eventId}/user/{userId}")
    Call<Void> cancelRegistration(@Path("eventId") String eventId, @Path("userId") String userId);
}
