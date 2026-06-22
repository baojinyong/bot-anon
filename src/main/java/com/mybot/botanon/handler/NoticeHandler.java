package com.mybot.botanon.handler;

import com.mybot.botanon.service.NapCatService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class NoticeHandler {

    private final NapCatService napCatService;

    @Value("${bot.qq}")
    private String botQq;

    private static final Random RANDOM = new Random();

    public void handle(Map<String, Object> event) {
        String noticeType = (String) event.get("notice_type");
        String subType = (String) event.get("sub_type");

        // 戳一戳
        if ("notify".equals(noticeType) && "poke".equals(subType)) {
            handlePoke(event);
        }

        // 群聊撤回
        if ("group_recall".equals(noticeType)) {
            handleRecall(event);
        }

        // 新人入群
        if ("group_increase".equals(noticeType)) {
            handleGroupIncrease(event);
        }

        // 退群/被踢
        if ("group_decrease".equals(noticeType)) {
            handleGroupDecrease(event, subType);
        }

        // 管理员变动
        if ("group_admin".equals(noticeType)) {
            handleGroupAdmin(event, subType);
        }
    }

    private void handlePoke(Map<String, Object> event) {
        Long targetId = ((Number) event.get("target_id")).longValue();
        Long senderId = ((Number) event.get("user_id")).longValue();
        if (!botQq.equals(String.valueOf(targetId))) return;

        List<String> replies = List.of(
                "诶诶诶干嘛戳我！",
                "？？？有事说事！",
                "哼，戳我干什么啦！",
                "再戳我我生气了啊！"
        );
        String reply = replies.get(RANDOM.nextInt(replies.size()));

        Object groupIdObj = event.get("group_id");
        if (groupIdObj != null) {
            napCatService.sendGroupMessage(((Number) groupIdObj).longValue(), reply);
        } else {
            napCatService.sendPrivateMessage(senderId, reply);
        }
    }

    private void handleRecall(Map<String, Object> event) {
        Long senderId = ((Number) event.get("user_id")).longValue();
        Object groupIdObj = event.get("group_id");

        List<String> replies = List.of(
                "诶，说了什么又不敢让人看啊！",
                "哦？撤回了？我已经看到了！",
                "啊这，欲盖弥彰！",
                "撤回也没用，我记住了！",
                "？？？发了又撤，很有意思哦"
        );
        String reply = replies.get(RANDOM.nextInt(replies.size()));

        if (groupIdObj != null) {
            napCatService.sendGroupMessage(((Number) groupIdObj).longValue(), reply);
        } else {
            napCatService.sendPrivateMessage(senderId, reply);
        }
    }

    private void handleGroupIncrease(Map<String, Object> event) {
        Long groupId = ((Number) event.get("group_id")).longValue();
        Long userId = ((Number) event.get("user_id")).longValue();
        String welcome = "[CQ:at,qq=" + userId + "] 哦，新人来了！我是千早爱音，MyGO!!!!!的传奇吉他手，欢迎加入！";
        napCatService.sendGroupMessage(groupId, welcome);
    }

    private void handleGroupDecrease(Map<String, Object> event, String subType) {
        Long groupId = ((Number) event.get("group_id")).longValue();
        if ("kick".equals(subType)) {
            napCatService.sendGroupMessage(groupId, "哦，有人被踢了，果然世界就是这么残酷。");
        } else {
            napCatService.sendGroupMessage(groupId, "诶，又少了一个人…");
        }
    }

    private void handleGroupAdmin(Map<String, Object> event, String subType) {
        Long groupId = ((Number) event.get("group_id")).longValue();
        Long userId = ((Number) event.get("user_id")).longValue();
        Long selfId = ((Number) event.get("self_id")).longValue(); // OneBot标准事件里自带self_id

        String msg;
        if (selfId.equals(userId)) {
            // bot自己被操作
            if ("set".equals(subType)) {
                msg = "哇，我现在也是管理员了！不过我本来就是会长出身，这种事驾轻就熟啦～";
            } else {
                msg = "唉，管理员被撤了……好吧，我本来也没太在意啦（才怪）";
            }
        } else {
            if ("set".equals(subType)) {
                msg = "[CQ:at,qq=" + userId + "] 哦？新管理员诞生了，不过我当年可是学生会长！没什么了不起的。";
            } else {
                msg = "[CQ:at,qq=" + userId + "] 啊，管理员没了…节哀。";
            }
        }
        napCatService.sendGroupMessage(groupId, msg);
    }
}