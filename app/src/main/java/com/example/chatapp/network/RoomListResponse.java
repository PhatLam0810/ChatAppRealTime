package com.example.chatapp.network;

import com.example.chatapp.models.Room;
import java.util.List;

public class RoomListResponse {
    private List<Room> rooms;

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }
}
