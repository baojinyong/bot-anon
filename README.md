# bot-anon

一个简单的 QQ 机器人小项目，Spring Boot + [NapCat](https://github.com/NapNeko/NapCatQQ)（OneBot 协议）+ DeepSeek API，作为 AI 角色扮演落地演示。

机器人角色为 **千早爱音**（BanG Dream! It's MyGO!!!!!），支持 AI 对话、关键词触发、群事件响应等。

## 功能

- **AI 对话** — 以千早爱音人设对话，上下文记忆（20 轮）
- **关键词触发** — 特定关键词触发图片、语音、表情包
- **事件响应** — 戳一戳、消息撤回、新人入群、退群/被踢、管理员变动
- **复读检测** — 群聊同一条消息出现 3 次自动复读
- **频率限制** — 每人每分钟最多 5 次 AI 调用

## 前置条件

- JDK 17+
- [NapCat](https://github.com/NapNeko/NapCatQQ) 已部署并运行（需开启 HTTP 服务端，NapCat 具体部署请参考其官方文档，此处不展开）
- DeepSeek API Key（[注册获取](https://platform.deepseek.com/)）

## 快速开始

### 1. 配置

复制项目内 `application-local.yaml.example` 至同目录，并重命名为 `application-local.yaml`
```bash
cp src/main/resources/application-local.yaml.example src/main/resources/application-local.yaml
```

编辑 `application-local.yaml`，填入实际值：

```yaml
bot:
  qq: "你的机器人QQ号"

deepseek:
  api-key: "sk-你的DeepSeek-API-Key"

napcat:
  url: http://127.0.0.1:3000
  token: "你的NapCat-Token"
```

### 2. 启动 NapCat

先启动 NapCat，确保其 HTTP 服务端正常运行，事件回调地址设为：

```
http://127.0.0.1:8080/onebot
```

### 3. 启动机器人

**命令行：**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

**或打包运行：**

```bash
./mvnw package -DskipTests
java -jar target/bot-anon-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

> 注意：必须指定 `local` profile，否则不会加载 `application-local.yaml`，所有配置项将为空白导致运行异常。

## 项目结构

```
src/main/java/com/mybot/botanon/
├── BotAnonApplication.java      # 启动类
├── controller/
│   └── BotController.java       # OneBot 事件接收（/onebot）
├── handler/
│   ├── MessageHandler.java      # 消息处理（AI对话、复读、关键词路由）
│   └── NoticeHandler.java       # 通知事件处理（戳一戳、撤回、入群等）
└── service/
    ├── DeepSeekService.java     # DeepSeek API 调用与对话记忆
    ├── NapCatService.java       # NapCat HTTP 消息发送
    ├── KeywordService.java      # 关键词触发（图片、语音、表情包）
    └── RateLimitService.java    # 频率限制
```

## License

MIT
