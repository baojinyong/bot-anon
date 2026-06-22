package com.mybot.botanon.service;

import com.google.gson.Gson;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NapCatService {

    @Value("${napcat.url}")
    private String napcatUrl;

    @Value("${napcat.token}")
    private String napcatToken;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    public void sendPrivateMessage(Long userId, String text) {
        String body = gson.toJson(Map.of("user_id", userId, "message", text));
        post(napcatUrl + "/send_private_msg", body);
    }

    public void sendGroupMessage(Long groupId, String text) {
        String body = gson.toJson(Map.of("group_id", groupId, "message", text));
        post(napcatUrl + "/send_group_msg", body);
    }

    public void sendMessage(String messageType, Long userId, Long groupId, String text) {
        if ("group".equals(messageType)) {
            sendGroupMessage(groupId, text);
        } else {
            sendPrivateMessage(userId, text);
        }
    }

    private void post(String url, String json) {
        okhttp3.RequestBody body = okhttp3.RequestBody.create(
                json, MediaType.get("application/json")
        );
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", "Bearer " + napcatToken)
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            System.out.println("发送结果: " + response.code());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}