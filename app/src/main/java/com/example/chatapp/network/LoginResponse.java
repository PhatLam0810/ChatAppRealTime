package com.example.chatapp.network;

import com.example.chatapp.models.User;

public class LoginResponse {
    private String token;
    private User user;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
