package com.example.chatapp.viewmodels;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.chatapp.models.Room;
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.network.RoomListResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomViewModel extends ViewModel {
    private MutableLiveData<List<Room>> rooms = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public LiveData<List<Room>> getRooms() {
        return rooms;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void fetchRooms(Context context) {
        isLoading.setValue(true);

        RetrofitClient.getApiService(context)
                .getMyChats(0, 50)
                .enqueue(new Callback<RoomListResponse>() {

                    @Override
                    public void onResponse(
                            Call<RoomListResponse> call,
                            Response<RoomListResponse> response
                    ) {
                        isLoading.setValue(false);

                        if (response.isSuccessful() && response.body() != null) {
                            rooms.setValue(response.body().getRooms());
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<RoomListResponse> call,
                            Throwable t
                    ) {
                        isLoading.setValue(false);
                    }
                });
    }
}
