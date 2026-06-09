package com.school.eventgates.data.remote.api;

import com.school.eventgates.data.remote.dto.SyncDtos;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface SyncApiService {
    @POST("sync/pull")
    Call<SyncDtos.PullResponse> pull(@Body Object emptyBody);

    @POST("sync/push")
    Call<SyncDtos.PushResponse> push(@Body SyncDtos.PushRequest request);
}
