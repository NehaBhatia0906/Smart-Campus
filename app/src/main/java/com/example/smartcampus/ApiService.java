package com.example.smartcampus;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    // This tells Retrofit to make a GET request to the "/posts" endpoint
    @GET("posts")
    Call<List<Notice>> getCampusNotices();
}
