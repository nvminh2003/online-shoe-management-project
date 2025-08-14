package com.example.prm392_onlineshoemanagement.Activity;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface FCMService {
    @Headers({
            "Content-Type: application/json",
            "Authorization: key=BObiPYYrV4iQwTnTKNTfaa4TQqh0X0RDHik44T72c3paoqopapFhptcm6sooIrarFcYb2AjRyjJgBDg-j6K7fNg"
    })
    @POST("fcm/send")
    Call<ResponseBody> sendNotification(@Body com.example.prm392_onlineshoemanagement.Model.FCMBody body);
}