package com.mybot.botanon.controller;

import com.google.gson.Gson;
import com.mybot.botanon.handler.MessageHandler;
import com.mybot.botanon.handler.NoticeHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class BotController {

    private final MessageHandler messageHandler;
    private final NoticeHandler noticeHandler;

    private final Gson gson = new Gson();

    @PostMapping("/onebot")
    public ResponseEntity<?> handleEvent(@RequestBody Map<String, Object> event) {
        //System.out.println("收到事件: " + gson.toJson(event));
        String postType = (String) event.get("post_type");

        switch (postType) {
            case "notice" -> noticeHandler.handle(event);
            case "message" -> messageHandler.handle(event);
        }

        return ResponseEntity.ok().build();
    }
}