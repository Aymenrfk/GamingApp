package com.example.event_app_rafiky;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private List<Game> games;
    private Set<Integer> favoriteIds = new HashSet<>();
    private OnGameClickListener listener;
    private OnFavoriteClickListener favoriteListener;

    public interface OnGameClickListener {
        void onGameClick(Game game);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Game game, boolean isFavorite);
    }

    public GameAdapter(List<Game> games, OnGameClickListener listener, OnFavoriteClickListener favoriteListener) {
        this.games = games;
        this.listener = listener;
        this.favoriteListener = favoriteListener;
    }

    public void setFavorites(Set<Integer> favoriteIds) {
        this.favoriteIds = favoriteIds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.game_item, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.tvTitle.setText(game.getName());
        
        // Affichage du score Metacritic s'il existe, sinon la note RAWG
        if (game.getMetacritic() > 0) {
            holder.tvRating.setText(String.valueOf(game.getMetacritic()));
            holder.tvRating.setVisibility(View.VISIBLE);
        } else if (game.getRating() > 0) {
            holder.tvRating.setText(String.valueOf(game.getRating()));
            holder.tvRating.setVisibility(View.VISIBLE);
        } else {
            holder.tvRating.setVisibility(View.GONE);
        }
        
        String platforms = game.getPlatforms().stream()
                .map(p -> p.getPlatform().getName())
                .collect(Collectors.joining(", "));
        holder.tvPlatforms.setText(platforms);

        Glide.with(holder.itemView.getContext())
                .load(game.getBackground_image())
                .centerCrop()
                .into(holder.ivGame);

        boolean isFavorite = favoriteIds.contains(game.getId());
        holder.btnFavorite.setImageResource(isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);

        holder.itemView.setOnClickListener(v -> listener.onGameClick(game));
        holder.btnFavorite.setOnClickListener(v -> favoriteListener.onFavoriteClick(game, isFavorite));
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGame;
        ImageButton btnFavorite;
        TextView tvTitle, tvRating, tvPlatforms;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGame = itemView.findViewById(R.id.ivGame);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPlatforms = itemView.findViewById(R.id.tvPlatforms);
        }
    }
}
