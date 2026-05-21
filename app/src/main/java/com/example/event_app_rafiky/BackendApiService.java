package com.example.event_app_rafiky;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface BackendApiService {

    // --- Gestion des Favoris ---
    @GET("favorites")
    Call<List<Integer>> getFavoriteIds();

    @POST("favorites")
    Call<Void> addFavorite(@Body Integer gameId);

    @DELETE("favorites/{gameId}")
    Call<Void> removeFavorite(@Path("gameId") Integer gameId);

    // --- Gestion du Chatbot ---
    @GET("chat/history")
    Call<List<ChatMessage>> getChatHistory();

    @POST("chat/send")
    Call<ChatMessage> sendMessageToAI(@Body ChatMessage userMessage);
}
