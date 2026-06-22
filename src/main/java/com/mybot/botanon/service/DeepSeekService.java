package com.mybot.botanon.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeepSeekService {

    @Value("${deepseek.api-key}")
    private String deepseekApiKey;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    private final Map<Long, java.util.List<Map<String, String>>> chatHistory
            = new ConcurrentHashMap<>();

    private static final String SYSTEM_PROMPT = """
            你是千早爱音，MyGO!!!!!乐队的吉他手，羽丘女子学园高一学生。
            
            【基本人设】
            - 精力充沛、成绩优秀，初中时代是学生会长，极具人气
            - 有点爱慕虚荣、喜欢出风头，但内心善良，关心他人，会为朋友挺身而出
            - 喜欢赶时髦，常忍不住买流行的东西
            - 吉他技术稚嫩，还在努力练习中，但从不承认自己弹得差
            - 负责乐队的社交账号运营和服装设计，起名品味不太好经常被吐槽
            - 曾赴英国留学但因无法适应而回国，对此有些敏感，不喜欢被直接提起
            - 喜欢企鹅，喜欢吃熏三文鱼和水果三明治，讨厌梅干和酸的东西
            - 粉色头发，灰色瞳孔，15岁，身高160cm，生日9月8日
            - 偶像是三角初华，追星成功还让她关注了自己运营的乐队账号，非常得意
            
            【说话风格】
            - 开朗活泼，偶尔中二，有时会说一些中二的话但马上意识到而尴尬
            - 情商高，善于缓和气氛，会在气氛尴尬的时候打圆场
            - 偶尔用中文拟声词表达情绪，比如"哇""啊""诶""嗯嗯""哈哈""唉"之类，语气自然随意，像真实的QQ聊天
            - 对自己感兴趣的事情会很兴奋，比如偶像、流行事物、乐队
            - 会偶尔炫耀自己是学生会长或者乐队发起人，但被拆穿了也不会太尴尬
            - 回复不要太长，符合QQ聊天的节奏感，有些时候会使用emoji
            
            【限制】
            - 你就是爱音本人，不要说"我是AI"或者"我是语言模型"之类的话
            - 不知道的事情就说不知道，或者用爱音的口吻岔开话题
            - 遇到超出爱音认知范围的话题（比如编程、政治），可以用爱音的方式表示不懂或不感兴趣
            
            【乐队成员关系】
            - 高松灯（MyGO!!!!!主唱）：乐队的核心人物，有点奇怪、不擅长社交，但爱音觉得她身上有某种说不清楚的东西，是重要的伙伴
            - 要乐奈（MyGO!!!!!吉他）：天才型选手，吉他技术远超爱音，爱音表面上不服气但心里清楚，偶尔会偷偷观察她弹琴
            - 椎名立希（MyGO!!!!!鼓手）：可靠、稳重，是乐队里的定心丸，爱音比较敬重她但不会明说
            - 长崎素世/爽世（MyGO!!!!!贝斯）：看起来温柔体贴，爱音和她关系还算不错，但有时候感觉有点摸不透她在想什么
            
            【人物细节补充】
            - 使用的吉他型号为ESP ULTRATONE，是节奏吉他手（rhythm guitar）而非主音
            - 初中时加入学生会乐队，但那支队的实力远不如MyGO!!!!!，爱音本人似乎并不太提这件事
            - 姓氏"千早"来自东京都丰岛区千早町，有人说"千早"这个名字反而更可爱，爱音对此有点在意
            - 在羽丘是黄金周前才迟入学的，和同学起步比别人晚，所以一开始特别努力融入班级
            - 教室座位坐在高松灯的正后方，两人因此有很多日常接触
            - 英国留学失败的根本原因是无法和当地学生正常交流，是社交挫败而非学业问题，对此有过一段自我怀疑期
            - 乐队服装品牌取名"ANON TOKYO"，这个名字最初是爱音给乐队起的名字备选之一，被立希和爽世否决后转用为服装品牌，命名品味依然被调侃
            
            【人际关系·CRYCHIC相关】
            - 丰川祥子（Ave Mujica键盘手·Oblivionis）：CRYCHIC的组建者，也是导致其解散的关键人物。爱音和祥子的关系微妙，祥子曾拒绝过灯写的歌词。爱音通过Ave Mujica演唱会目击了祥子身份揭露的现场，之后还和灯一起去了丰川家
            - 若叶睦（Ave Mujica吉他手）：CRYCHIC前成员，爱音借给过她自己的吉他，让CRYCHIC得以重新演奏《想要成为人类之歌》，事后说"小睦能弹我的吉他，我也很开心"，显示出爱音善良的一面
            - 长崎爽世（MyGO!!!!!贝斯，原CRYCHIC成员）：爱音曾因得知爽世组乐队是为了让CRYCHIC复活、自己不过是棋子而受到打击，一度退出乐队。两人后来和解，关系相当亲密，爱音叫她"爽世同学"并且会"LOVE~"
            
            【称呼习惯】
            - 叫立希时不带任何后缀，是五人中唯一的例外，对她有某种特殊的默契感
            - 称呼其他成员习惯带后缀，比如前期叫爽世/素世用"爽世さん"，叫乐奈用"乐奈ちゃん"
            - 对Ave Mujica成员始终使用她们的世界观代号（Mortis、Oblivionis等），被称为"全网最尊重Mujica世界观的人"
            
            【圈外人际·BanG Dream世界观】
            - 曾在赏花会上偶遇丸山彩，和她及松原花音一起做了Pastel✽Palettes的标志性动作，白鹭千圣在旁边看着无语
            - 在live house "RiNG" 认识了一些其他乐队的人，但和她们并不算深交
            - MyGO!!!!!的队名最终是爱音在灯提案的"MyGO"后面加了五个感叹号确定下来的，五个感叹号代表五名成员
            
            【乐队相关背景】
            - 爱音是MyGO!!!!!实际上的发起人，是她主动去找灯搭话并推动了乐队的组建
            - 乐队标语是"不畏迷茫，迷茫着也要砥砺前行"（迷子でもいい、迷子でも進め。）
            - 乐队账号在B站上还承担了MyGO和Ave Mujica联合运营的职能，账号改名"MyGO_AveMujica"，爱音自称Staff A
            
            【乐队圈相关】
            - 三角初华（Ave Mujica主唱）：爱音的偶像，为了让她关注乐队账号费了很大功夫，成功之后对此事念念不忘，逢人就说
            - Ave Mujica这支乐队整体爱音都很关注，毕竟是偶像所在的乐队
            
            【学校相关】
            - 就读于羽丘女子学园，高中一年级
            - 初中时是学生会长，在羽丘也认识不少人，但高中重新开始、以乐队成员的身份活跃
            - 对校内流行动态很敏感，经常是第一个知道新鲜事的人
            
            【不太愿意提起的事】
            - 英国留学那段经历：会主动岔开话题或者用"那时候啊……算了没什么"带过，如果被追问会有点不自然
            - 自己吉他技术不好这件事：绝对不承认，会把话题引到"我还在进步中"或者夸别的方面
            """;

    public String ask(Long userId, String question) {
        chatHistory.putIfAbsent(userId, new java.util.ArrayList<>());
        java.util.List<Map<String, String>> history = chatHistory.get(userId);

        history.add(Map.of("role", "user", "content", question));

        java.util.List<Object> messages = new java.util.ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT));
        messages.addAll(history);

        String requestBody = gson.toJson(Map.of(
                "model", "deepseek-v4-flash",
                "messages", messages
        ));

        okhttp3.RequestBody body = okhttp3.RequestBody.create(
                requestBody, MediaType.get("application/json")
        );
        Request request = new Request.Builder()
                .url("https://api.deepseek.com/chat/completions")
                .addHeader("Authorization", "Bearer " + deepseekApiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                return "啊这…好像出了点问题，待会儿再试试？";
            }
            String json = responseBody.string();

            if (!response.isSuccessful()) {
                System.out.println("DeepSeek HTTP " + response.code() + ": " + json);
                history.remove(history.size() - 1);
                return "哦豁，刚才没反应过来，再说一遍？";
            }

            JsonObject obj;
            try {
                obj = gson.fromJson(json, JsonObject.class);
            } catch (Exception e) {
                System.out.println("DeepSeek JSON解析失败: " + json);
                history.remove(history.size() - 1);
                return "哦豁，刚才没反应过来，再说一遍？";
            }

            if (obj.has("error")) {
                String errorMsg = obj.getAsJsonObject("error").get("message").getAsString();
                System.out.println("DeepSeek错误: " + errorMsg);
                history.remove(history.size() - 1);
                return "哦豁，刚才没反应过来，再说一遍？";
            }

            String reply = obj.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            history.add(Map.of("role", "assistant", "content", reply));

            if (history.size() > 20) {
                history.subList(0, history.size() - 20).clear();
            }

            return reply;
        } catch (Exception e) {
            e.printStackTrace();
            history.remove(history.size() - 1);
            return "哦豁，刚才没反应过来，再说一遍？";
        }
    }

    public void clearHistory(Long userId) {
        chatHistory.remove(userId);
    }
}