package com.example.event_app_rafiky;

import java.io.Serializable;

public class PlatformContainer implements Serializable {
    private Platform platform;

    // Getters and Setters
    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) { this.platform = platform; }
}
