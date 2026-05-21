package com.example.event_app_rafiky;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class BackendClient {
    // 10.0.2.2 est l'adresse de ton localhost PC pour l'émulateur Android
    private static final String BASE_URL = "http://10.0.2.2:8080/api/";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        // On intercepte chaque requête pour ajouter le Token Firebase si l'utilisateur est connecté
                        Request.Builder ongoing = chain.request().newBuilder();
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if (user != null) {
                            // Note: Dans un vrai projet, on récupère le token de façon asynchrone (user.getIdToken)
                            // Pour simplifier l'intégration initiale, on passe l'UID
                            ongoing.addHeader("Authorization", "Bearer " + user.getUid());
                        }
                        return chain.proceed(ongoing.build());
                    })
                    .connectTimeout(5, TimeUnit.MINUTES)
                    .readTimeout(5, TimeUnit.MINUTES)
                    .writeTimeout(5, TimeUnit.MINUTES)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
