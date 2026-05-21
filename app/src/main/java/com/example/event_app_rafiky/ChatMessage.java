package com.example.event_app_rafiky;

import com.google.gson.annotations.SerializedName;

public class ChatMessage {
    // 'text' est le nom exact dans ton backend
    @SerializedName("text")
    private String content;
    
    // 'isUser' est le nom que Jackson (Spring) attend pour mapper vers un boolean isUser
    @SerializedName("isUser") 
    private boolean isUser;

    public ChatMessage() {}

    public ChatMessage(String content, boolean isUser) {
        this.content = content;
        this.isUser = isUser;
    }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public boolean isUser() { return isUser; }
    public void setUser(boolean user) { isUser = user; }
    
    public String getText() { return content; }
    public void setText(String text) { this.content = text; }
}
