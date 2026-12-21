package com.moiz.artvault;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Android emulator -> your PC. On a real phone use your PC's Wi-Fi IP, e.g. "http://192.168.1.5:3000/"
    public static final String BASE_URL = "http://10.0.2.2:3000/";

    private static ApiService service;

    public static ApiService get() {
        if (service == null) {
            service = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return service;
    }

    /** Server returns "/uploads/x.jpg"; make it a full URL. */
    public static String fullUrl(String path) {
        if (path == null) return null;
        return BASE_URL.substring(0, BASE_URL.length() - 1) + path;
    }
}
