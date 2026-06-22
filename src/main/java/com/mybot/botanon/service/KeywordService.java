package com.mybot.botanon.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class KeywordService {

    private final NapCatService napCatService;

    @Value("${storage.base-path}")
    private String storageBasePath;

    private static final Random RANDOM = new Random();

    public boolean handle(String messageType, Long userId, Long groupId, String content) {
        String basePath = Paths.get(storageBasePath).toAbsolutePath().toString().replace("\\", "/");

        if (content.contains("丰川集团")) {
            String imagePath = "[CQ:image,file=file:///" + basePath + "/images/tgw.jpg]";
            String text = "🤜😯👆T✋😃👌G🖐️😉🖐️W😃👐集团♡\n🤜😯👆と✋😃👌が🖐️😉🖐️わ😃👐グループ♡";
            napCatService.sendMessage(messageType, userId, groupId, imagePath);
            napCatService.sendMessage(messageType, userId, groupId, text);
            return true;
        }

        if (content.contains("播放春日影") || content.contains("演奏春日影")) {
            String audioPath = "[CQ:record,file=file:///" + basePath + "/audio/haruhikage.mp3]";
            napCatService.sendMessage(messageType, userId, groupId, audioPath);
            return true;
        }

        if (content.contains("来张表情包")) {
            String sticker = getRandomSticker(basePath);
            String reply = sticker != null ? sticker : "啊，我找不到表情包了！";
            napCatService.sendMessage(messageType, userId, groupId, reply);
            return true;
        }

        return false;
    }

    private String getRandomSticker(String basePath) {
        java.io.File dir = new java.io.File(basePath + "/images/stickers/");
        java.io.File[] files = dir.listFiles((f, name) ->
                name.endsWith(".jpg") || name.endsWith(".png") || name.endsWith(".gif")
        );
        if (files == null || files.length == 0) return null;
        java.io.File chosen = files[RANDOM.nextInt(files.length)];
        return "[CQ:image,file=file:///" + chosen.getAbsolutePath().replace("\\", "/") + "]";
    }
}