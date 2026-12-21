package com.moiz.artvault;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("api/artworks")
    Call<List<Artwork>> list(@Query("category") String category,
                             @Query("q") String q,
                             @Query("saved") Integer saved);

    @GET("api/artworks/{id}")
    Call<Artwork> get(@Path("id") int id);

    @Multipart
    @POST("api/artworks")
    Call<Artwork> upload(@Part("title") RequestBody title,
                         @Part("artist") RequestBody artist,
                         @Part("category") RequestBody category,
                         @Part("description") RequestBody description,
                         @Part MultipartBody.Part image);

    @POST("api/artworks/{id}/like")
    Call<Artwork> like(@Path("id") int id);

    @POST("api/artworks/{id}/save")
    Call<Artwork> toggleSave(@Path("id") int id);
}
