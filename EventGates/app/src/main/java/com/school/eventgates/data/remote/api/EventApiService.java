package com.school.eventgates.data.remote.api;

import com.school.eventgates.data.remote.dto.EventDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Backend API contract for events.
 * Ready to connect once the server is deployed.
 * Base URL will be configured in RetrofitClient.
 */
public interface EventApiService {
    @GET("events")
    Call<List<EventDto>> getEvents();

    @GET("events/{id}")
    Call<EventDto> getEvent(@Path("id") String id);

    @GET("events/organizer/{organizerId}")
    Call<List<EventDto>> getEventsByOrganizer(@Path("organizerId") String organizerId);

    @POST("events")
    Call<EventDto> createEvent(@Body EventDto event);

    @PUT("events/{id}")
    Call<EventDto> updateEvent(@Path("id") String id, @Body EventDto event);

    @DELETE("events/{id}")
    Call<Void> deleteEvent(@Path("id") String id);
}
