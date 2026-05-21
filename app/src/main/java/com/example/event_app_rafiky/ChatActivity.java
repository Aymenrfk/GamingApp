package com.example.event_app_rafiky;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {
    private RecyclerView rvChat;
    private ChatAdapter adapter;
    private List<ChatMessage> messages = new ArrayList<>();
    private EditText etMessage;
    private ImageButton btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        adapter = new ChatAdapter(messages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Commencer par le bas
        rvChat.setLayoutManager(layoutManager);
        rvChat.setAdapter(adapter);

        // Charger l'historique depuis ton backend
        loadChatHistory();

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                sendMessageToBackend(text);
            }
        });
    }

    private void loadChatHistory() {
        BackendApiService service = BackendClient.getClient().create(BackendApiService.class);
        service.getChatHistory().enqueue(new Callback<List<ChatMessage>>() {
            @Override
            public void onResponse(Call<List<ChatMessage>> call, Response<List<ChatMessage>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    messages.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    rvChat.scrollToPosition(messages.size() - 1);
                }
            }

            @Override
            public void onFailure(Call<List<ChatMessage>> call, Throwable t) {
                Log.e("Backend", "Erreur historique: " + t.getMessage());
            }
        });
    }

    private void sendMessageToBackend(String text) {
        // 1. Affichage instantané du message utilisateur
        ChatMessage userMsg = new ChatMessage(text, true);
        messages.add(userMsg);
        int userPos = messages.size() - 1;
        adapter.notifyItemInserted(userPos);
        rvChat.scrollToPosition(userPos);
        etMessage.setText(""); // Vider le champ

        // 2. Affichage du message temporaire "réfléchit"
        ChatMessage thinkingMsg = new ChatMessage("L'IA réfléchit...", false);
        messages.add(thinkingMsg);
        int thinkingPos = messages.size() - 1;
        adapter.notifyItemInserted(thinkingPos);
        rvChat.scrollToPosition(thinkingPos);

        BackendApiService service = BackendClient.getClient().create(BackendApiService.class);
        service.sendMessageToAI(userMsg).enqueue(new Callback<ChatMessage>() {
            @Override
            public void onResponse(Call<ChatMessage> call, Response<ChatMessage> response) {
                // 3. Suppression sécurisée du message "réfléchit"
                int currentThinkingPos = messages.indexOf(thinkingMsg);
                if (currentThinkingPos != -1) {
                    messages.remove(currentThinkingPos);
                    adapter.notifyItemRemoved(currentThinkingPos);
                }

                if (response.isSuccessful() && response.body() != null) {
                    // 4. Affichage de la réponse réelle
                    ChatMessage aiMsg = response.body();
                    messages.add(aiMsg);
                    int aiPos = messages.size() - 1;
                    adapter.notifyItemInserted(aiPos);
                    rvChat.scrollToPosition(aiPos);
                } else {
                    Toast.makeText(ChatActivity.this, "Erreur serveur", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ChatMessage> call, Throwable t) {
                int currentThinkingPos = messages.indexOf(thinkingMsg);
                if (currentThinkingPos != -1) {
                    messages.remove(currentThinkingPos);
                    adapter.notifyItemRemoved(currentThinkingPos);
                }
                Toast.makeText(ChatActivity.this, "Erreur de connexion (Timeout ?)", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
