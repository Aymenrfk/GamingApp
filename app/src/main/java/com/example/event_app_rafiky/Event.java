package com.example.event_app_rafiky;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Event extends AppCompatActivity {
    private RecyclerView rvGames;
    private GameAdapter adapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private EditText etSearch;
    private ImageButton btnFilterFavorites;
    private ImageButton btnProfile;
    private ImageButton btnVoiceSearch;
    private ImageButton btnCameraSearch;
    private com.google.android.material.floatingactionbutton.FloatingActionButton fabChat;
    private ChipGroup chipGroupPlatforms;
    
    private List<Game> gameList = new ArrayList<>();
    private List<Game> displayList = new ArrayList<>();
    private Set<Integer> favoriteIds = new HashSet<>();
    private boolean isFilterActive = false;
    private String selectedPlatformId = null;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Permission caméra requise pour cette fonctionnalité", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        recognizeTextFromImage(imageBitmap);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> voiceSearchLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String query = matches.get(0);
                        etSearch.setText(query);
                        fetchGames(query, selectedPlatformId);
                    }
                }
            }
    );
    
    private DatabaseReference mDatabase;
    private String userId;
    
    // API KEY
    private static final String API_KEY = BuildConfig.RAWG_API_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event);
        
        userId = FirebaseAuth.getInstance().getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        
        rvGames = findViewById(R.id.rvGames);
        progressBar = findViewById(R.id.progressBar);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        etSearch = findViewById(R.id.etSearch);
        btnFilterFavorites = findViewById(R.id.btnFilterFavorites);
        btnProfile = findViewById(R.id.btnProfile);
        btnVoiceSearch = findViewById(R.id.btnVoiceSearch);
        btnCameraSearch = findViewById(R.id.btnCameraSearch);
        chipGroupPlatforms = findViewById(R.id.chipGroupPlatforms);
        fabChat = findViewById(R.id.fabChat);
        
        setupRecyclerView();
        listenForFavorites();
        setupPlatformFilter();
        
        swipeRefresh.setOnRefreshListener(() -> fetchGames(etSearch.getText().toString(), selectedPlatformId));

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                fetchGames(etSearch.getText().toString(), selectedPlatformId);
                return true;
            }
            return false;
        });

        btnFilterFavorites.setOnClickListener(v -> toggleFilter());
        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Event.this, ProfileActivity.class);
            startActivity(intent);
        });

        btnVoiceSearch.setOnClickListener(v -> startVoiceSearch());
        btnCameraSearch.setOnClickListener(v -> startCameraSearch());

        fabChat.setOnClickListener(v -> {
            Intent intent = new Intent(Event.this, ChatActivity.class);
            startActivity(intent);
        });

        fetchGames(null, null);
    }

    private void setupPlatformFilter() {
        chipGroupPlatforms.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty() || checkedIds.get(0) == R.id.chipAll) {
                selectedPlatformId = null;
            } else {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chipPC) selectedPlatformId = "4";
                else if (checkedId == R.id.chipPS5) selectedPlatformId = "187";
                else if (checkedId == R.id.chipXbox) selectedPlatformId = "186";
                else if (checkedId == R.id.chipSwitch) selectedPlatformId = "7";
                else if (checkedId == R.id.chipAndroid) selectedPlatformId = "21";
            }
            fetchGames(etSearch.getText().toString(), selectedPlatformId);
        });
    }

    private void setupRecyclerView() {
        adapter = new GameAdapter(displayList, 
            game -> {
                Intent intent = new Intent(Event.this, GameDetailActivity.class);
                intent.putExtra("game", game);
                startActivity(intent);
            },
            (game, isFavorite) -> toggleFavorite(game, isFavorite)
        );
        rvGames.setLayoutManager(new LinearLayoutManager(this));
        rvGames.setAdapter(adapter);
    }

    private void toggleFilter() {
        isFilterActive = !isFilterActive;
        btnFilterFavorites.setImageResource(isFilterActive ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
        applyFilter();
    }

    private void applyFilter() {
        displayList.clear();
        if (isFilterActive) {
            displayList.addAll(gameList.stream()
                .filter(game -> favoriteIds.contains(game.getId()))
                .collect(Collectors.toList()));
        } else {
            displayList.addAll(gameList);
        }
        adapter.notifyDataSetChanged();
    }

    private void listenForFavorites() {
        BackendApiService service = BackendClient.getClient().create(BackendApiService.class);
        service.getFavoriteIds().enqueue(new Callback<List<Integer>>() {
            @Override
            public void onResponse(Call<List<Integer>> call, Response<List<Integer>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    favoriteIds.clear();
                    favoriteIds.addAll(response.body());
                    adapter.setFavorites(favoriteIds);
                    if (isFilterActive) applyFilter();
                }
            }

            @Override
            public void onFailure(Call<List<Integer>> call, Throwable t) {
                Log.e("Backend", "Erreur favoris: " + t.getMessage());
            }
        });
    }

    private void toggleFavorite(Game game, boolean isFavorite) {
        BackendApiService service = BackendClient.getClient().create(BackendApiService.class);
        Call<Void> call;
        
        if (isFavorite) {
            call = service.removeFavorite(game.getId());
        } else {
            call = service.addFavorite(game.getId());
        }

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    listenForFavorites(); // Refresh local list
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("Backend", "Erreur toggle: " + t.getMessage());
            }
        });
    }

    private void fetchGames(String query, String platforms) {
        if (swipeRefresh != null && !swipeRefresh.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        RawgApiService service = RetrofitClient.getClient().create(RawgApiService.class);
        Call<GameResponse> call = service.getGames(API_KEY, query, platforms);

        call.enqueue(new Callback<GameResponse>() {
            @Override
            public void onResponse(Call<GameResponse> call, Response<GameResponse> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    gameList.clear();
                    gameList.addAll(response.body().getResults());
                    applyFilter(); // This will populate displayList
                }
            }

            @Override
            public void onFailure(Call<GameResponse> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                Log.e("API", "Erreur: " + t.getMessage());
            }
        });
    }

    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Search for a game...");

        try {
            voiceSearchLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Voice search is not supported on your device.", Toast.LENGTH_SHORT).show();
        }
    }

    private void startCameraSearch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Camera not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void recognizeTextFromImage(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        progressBar.setVisibility(View.VISIBLE);
        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    progressBar.setVisibility(View.GONE);
                    String resultText = visionText.getText();
                    if (!resultText.isEmpty()) {
                        // We take the first few lines or just the whole block and search
                        // For games, often the title is the biggest text.
                        // Here we just put it in the search bar and fetch.
                        String query = resultText.replace("\n", " ").trim();
                        etSearch.setText(query);
                        fetchGames(query, selectedPlatformId);
                    } else {
                        Toast.makeText(Event.this, "No text recognized", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e("MLKit", "Error: " + e.getMessage());
                    Toast.makeText(Event.this, "Recognition failed", Toast.LENGTH_SHORT).show();
                });
    }
}
