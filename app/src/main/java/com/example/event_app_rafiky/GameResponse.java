package com.example.event_app_rafiky;

import java.util.List;

public class GameResponse {
    private int count;
    private List<Game> results;

    // Getters and Setters
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public List<Game> getResults() { return results; }
    public void setResults(List<Game> results) { this.results = results; }
}
