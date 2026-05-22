package com.example.chatapp.network;

import com.example.chatapp.models.User;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserListResponse {
    private int total;
    private List<User> users;
    private String message;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
