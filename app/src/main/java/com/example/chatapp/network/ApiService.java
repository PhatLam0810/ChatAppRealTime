package com.example.chatapp.network;

import com.example.chatapp.models.Message;
import com.example.chatapp.models.MessageReadState;
import com.example.chatapp.models.Room;
import com.example.chatapp.models.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("/api/auth/register")
    Call<User> register(@Body Map<String, String> body);

    @POST("/api/auth/login")
    Call<LoginResponse> login(@Body Map<String, String> body);

    @GET("/api/user/me")
    Call<User> getMe();

    @GET("/api/user/{userId}")
    Call<User> getUser(@Path("userId") String userId);

    @PUT("/api/user/update")
    Call<Map<String, Object>> updateProfile(@Body Map<String, String> body);

    @POST("/api/room/create-or-get")
    Call<Room> createOrGetRoom(@Body Map<String, String> body);

    @GET("/api/room/my-chats")
    Call<RoomListResponse> getMyChats(@Query("skip") int skip, @Query("take") int take);

    @GET("/api/room/users-to-chat")
    Call<UserListResponse> getUsersToChat(@Query("skip") int skip, @Query("take") int take);

    @GET("/api/room/{roomId}")
    Call<Room> getRoom(@Path("roomId") String roomId);

    @DELETE("/api/room/{roomId}")
    Call<Map<String, String>> deleteRoom(@Path("roomId") String roomId);

    @GET("/api/room/{roomId}/messages")
    Call<MessageListResponse> getMessages(@Path("roomId") String roomId, @Query("skip") int skip, @Query("take") int take);

    @POST("/api/message/{messageId}/mark-read")
    Call<MessageReadState> markRead(@Path("messageId") String messageId);

    @Multipart
    @POST("/api/upload/image")
    Call<Map<String, String>> uploadImage(@Part MultipartBody.Part file);
}
