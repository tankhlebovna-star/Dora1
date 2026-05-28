package com.example.dora.data.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {
    @GET("books/v1/volumes")
    Call<GoogleBookResponse> searchBooks(
            @Query("q") String query,
            @Query("key") String apiKey
    );
}