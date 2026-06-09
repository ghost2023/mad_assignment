package com.school.eventgates.data.remote;

import com.school.eventgates.data.remote.api.AuthApiService;
import com.school.eventgates.data.remote.api.EventApiService;
import com.school.eventgates.data.remote.api.RegistrationApiService;
import com.school.eventgates.data.remote.api.SyncApiService;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:5000/api/";
    private static volatile RetrofitClient INSTANCE;

    private static String authToken;

    private final Retrofit retrofit;
    private final EventApiService eventApi;
    private final AuthApiService authApi;
    private final RegistrationApiService registrationApi;
    private final SyncApiService syncApi;

    private RetrofitClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = chain -> {
            okhttp3.Request original = chain.request();
            if (authToken != null && !authToken.isEmpty()) {
                okhttp3.Request.Builder builder = original.newBuilder()
                        .header("Authorization", "Bearer " + authToken);
                return chain.proceed(builder.build());
            }
            return chain.proceed(original);
        };

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        eventApi = retrofit.create(EventApiService.class);
        authApi = retrofit.create(AuthApiService.class);
        registrationApi = retrofit.create(RegistrationApiService.class);
        syncApi = retrofit.create(SyncApiService.class);
    }

    public static RetrofitClient getInstance() {
        if (INSTANCE == null) {
            synchronized (RetrofitClient.class) {
                if (INSTANCE == null) {
                    INSTANCE = new RetrofitClient();
                }
            }
        }
        return INSTANCE;
    }

    public static void setAuthToken(String token) { authToken = token; }
    public static String getAuthToken() { return authToken; }

    public EventApiService getEventApi() { return eventApi; }
    public AuthApiService getAuthApi() { return authApi; }
    public RegistrationApiService getRegistrationApi() { return registrationApi; }
    public SyncApiService getSyncApi() { return syncApi; }
}
