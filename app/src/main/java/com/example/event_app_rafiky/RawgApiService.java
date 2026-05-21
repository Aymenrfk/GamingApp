package com.example.event_app_rafiky;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RawgApiService {
    @GET("games")
    Call<GameResponse> getGames(
        @Query("key") String apiKey,
        @Query("search") String query,
        @Query("platforms") String platforms
    );
}
