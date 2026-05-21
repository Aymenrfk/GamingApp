package com.example.event_app_rafiky;

import java.io.Serializable;
import java.util.List;

public class Game implements Serializable {
    private int id;
    private String name;
    private String background_image;
    private double rating;
    private String released;
    private int metacritic;
    private List<PlatformContainer> platforms;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBackground_image() { return background_image; }
    public void setBackground_image(String background_image) { this.background_image = background_image; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getReleased() { return released; }
    public void setReleased(String released) { this.released = released; }
    public int getMetacritic() { return metacritic; }
    public void setMetacritic(int metacritic) { this.metacritic = metacritic; }
    public List<PlatformContainer> getPlatforms() { return platforms; }
    public void setPlatforms(List<PlatformContainer> platforms) { this.platforms = platforms; }
}
