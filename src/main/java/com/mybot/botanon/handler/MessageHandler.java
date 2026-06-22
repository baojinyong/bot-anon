package com.mybot.botanon.handler;

import com.mybot.botanon.service.DeepSeekService;
import com.mybot.botanon.service.KeywordService;
import com.mybot.botanon.service.NapCatService;
import com.mybot.botanon.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class MessageHandler {

    private final NapCatService napCatService;
    private final DeepSeekService deepSeekService;
    private final RateLimitService rateLimitService;
    private final KeywordService keywordService;

    @Value("${bot.qq}")
    private String botQq;

    // 复读机
    private final Map<Long, String> lastGroupMessage = new ConcurrentHashMap<>();
    private final Map<Long, Integer> repeatCount = new ConcurrentHashMap<>();

    public void handle(Map<String, Object> event) {
        String messageType = (String) event.get("message_type");
        String content = (String) event.get("raw_message");
        Long userId = ((Number) event.get("user_id")).longValue();

        // 私聊清除记忆
        if ("private".equals(messageType) && "忘掉一切".equals(content)) {
            deepSeekService.clearHistory(userId);
            napCatService.sendPrivateMessage(userId, "哦，重置了啊…那从头开始吧，我叫千早爱音！");
            return;
        }

        // 关键词触发
        Long groupId = "group".equals(messageType)
                ? ((Number) event.get("group_id")).longValue() : null;

        if (keywordService.handle(messageType, userId, groupId, content)) return;

        // 私聊/群聊分发
        switch (messageType) {
            case "private" -> handlePrivate(userId, content);
            case "group" -> handleGroup(userId, groupId, content);
        }
    }

    private void handlePrivate(Long userId, String content) {
        if (rateLimitService.isRateLimited(userId)) {
            napCatService.sendPrivateMessage(userId, "哇你问得也太快了，让我缓缓！");
        } else {
            napCatService.sendPrivateMessage(userId, deepSeekService.ask(userId, content));
        }
    }

    private void handleGroup(Long userId, Long groupId, String content) {
        checkRepeat(groupId, content);

        String atTag = "[CQ:at,qq=" + botQq + "]";
        if (!content.contains(atTag)) return;

        String question = content.replace(atTag, "").trim();
        if (question.isEmpty()) return;

        // 群聊清除记忆
        if ("忘掉一切".equals(question)) {
            deepSeekService.clearHistory(userId);
            napCatService.sendGroupMessage(groupId, "哦，重置了啊…那从头开始吧，我叫千早爱音！");
            return;
        }

        if (rateLimitService.isRateLimited(userId)) {
            napCatService.sendGroupMessage(groupId, "哇你问得也太快了，让我缓缓！");
        } else {
            napCatService.sendGroupMessage(groupId, deepSeekService.ask(userId, question));
        }
    }

    private void checkRepeat(Long groupId, String content) {
        String last = lastGroupMessage.get(groupId);
        if (content.equals(last)) {
            int count = repeatCount.merge(groupId, 1, Integer::sum);
            if (count == 3) {
                napCatService.sendGroupMessage(groupId, content);
                repeatCount.put(groupId, 0);
            }
        } else {
            lastGroupMessage.put(groupId, content);
            repeatCount.put(groupId, 1);
        }
    }
}