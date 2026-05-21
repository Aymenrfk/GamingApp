package com.example.event_app_rafiky;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import java.util.stream.Collectors;

public class GameDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        Game game = (Game) getIntent().getSerializableExtra("game");
        if (game == null) {
            finish();
            return;
        }

        ImageView ivBackground = findViewById(R.id.ivDetailBackground);
        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvRating = findViewById(R.id.tvDetailRating);
        TextView tvMetacritic = findViewById(R.id.tvMetacritic);
        TextView tvReleased = findViewById(R.id.tvReleasedDate);
        TextView tvPlatforms = findViewById(R.id.tvDetailPlatforms);

        Glide.with(this).load(game.getBackground_image()).into(ivBackground);
        tvTitle.setText(game.getName());
        tvRating.setText(String.valueOf(game.getRating()));
        tvMetacritic.setText(String.valueOf(game.getMetacritic()));
        tvReleased.setText("Released: " + (game.getReleased() != null ? game.getReleased() : "N/A"));

        String platforms = game.getPlatforms().stream()
                .map(p -> p.getPlatform().getName())
                .collect(Collectors.joining(", "));
        tvPlatforms.setText(platforms);

        btnBack.setOnClickListener(v -> finish());
    }
}
