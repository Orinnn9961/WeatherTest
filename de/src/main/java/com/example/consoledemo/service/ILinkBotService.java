package com.example.consoledemo.service;

import com.github.wechat.ilink.sdk.ILinkClient;
import com.github.wechat.ilink.sdk.core.config.ILinkConfig;
import com.github.wechat.ilink.sdk.core.listener.OnLoginListener;
import com.github.wechat.ilink.sdk.core.listener.OnMessageListener;
import com.github.wechat.ilink.sdk.core.login.LoginContext;
import com.github.wechat.ilink.sdk.core.model.WeixinMessage;
import jakarta.annotation.PreDestroy;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 微信 iLink Bot 核心服务
 * <p>
 * 管理 ILinkClient 生命周期：初始化、扫码登录、消息收发
 */
@Slf4j
@Service
@ConfigurationProperties(prefix = "ilink")
public class ILinkBotService {

    @Setter
    private int connectTimeoutMs = 35000;
    @Setter
    private int readTimeoutMs = 35000;
    @Setter
    private int httpMaxRetries = 3;
    @Setter
    private boolean heartbeatEnabled = true;

    private ILinkClient client;
    private volatile boolean loggedIn;
    private volatile boolean running;
    private volatile String botId;
    private Thread pollingThread;

    /**
     * 初始化客户端，注册消息回调
     */
    public void init() {
        if (client != null) {
            log.warn("ILinkClient 已初始化");
            return;
        }

        client = ILinkClient.builder()
                .config(ILinkConfig.builder()
                        .connectTimeoutMs(connectTimeoutMs)
                        .readTimeoutMs(readTimeoutMs)
                        .httpMaxRetries(httpMaxRetries)
                        .heartbeatEnabled(heartbeatEnabled)
                        .build())
                .onLogin(new OnLoginListener() {
                    @Override
                    public void onLoginSuccess(LoginContext context) {
                        loggedIn = true;
                        botId = context.getBotId();
                        log.info("iLink 登录成功: botId={}", botId);
                        System.out.println("\n>>> 微信 Bot 登录成功! botId=" + botId + " <<<\n");
                        startPolling();
                    }

                    @Override
                    public void onLoginFailure(Throwable throwable) {
                        loggedIn = false;
                        log.error("iLink 登录失败: {}", throwable.getMessage());
                    }
                })
                .onMessage(new OnMessageListener() {
                    @Override
                    public void onMessages(List<WeixinMessage> messages) {
                        handleMessages(messages);
                    }
                })
                .build();

        log.info("ILinkClient 初始化完成");
    }

    /**
     * 获取二维码并开始登录
     *
     * @return 二维码内容字符串
     */
    public String login() {
        init();

        if (loggedIn) {
            return "已登录: botId=" + botId;
        }

        try {
            String qrCode = client.executeLogin();
            log.info("获取到二维码: length={}", qrCode.length());

            // 异步等待登录完成，然后启动消息轮询
            CompletableFuture.runAsync(() -> {
                try {
                    LoginContext context = client.getLoginFuture().get();
                    loggedIn = true;
                    botId = context.getBotId();
                    log.info("登录完成: botId={}", botId);
                    startPolling();
                } catch (Exception e) {
                    log.error("等待登录完成失败", e);
                }
            });

            return qrCode;
        } catch (Exception e) {
            log.error("获取二维码失败", e);
            return "登录失败: " + e.getMessage();
        }
    }

    /**
     * 发送文本消息
     */
    public void sendText(String userId, String content) {
        if (!loggedIn || client == null) {
            log.warn("未登录，无法发送消息");
            return;
        }
        try {
            client.sendText(userId, content);
            log.info("已发送: to={}, content={}", userId, content);
        } catch (IOException e) {
            log.error("发送消息失败: to={}", userId, e);
        }
    }

    /**
     * 获取 bot 状态
     */
    public String getStatus() {
        if (client == null) {
            return "未初始化（输入 ilink login 开始）";
        }
        if (loggedIn) {
            return "已登录 | botId: " + botId;
        }
        return "等待扫码登录中...";
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    /**
     * 处理收到的微信消息（回调线程）
     */
    private void handleMessages(List<WeixinMessage> messages) {
        log.info("收到 {} 条微信消息", messages.size());

        for (WeixinMessage msg : messages) {
            String fromUser = msg.getFrom_user_id();
            log.info("消息: from={}, items={}", fromUser,
                    msg.getItem_list() != null ? msg.getItem_list().size() : 0);

            if (msg.getItem_list() != null) {
                for (var item : msg.getItem_list()) {
                    try {
                        // 文本消息 → 回显
                        if (item.getText_item() != null) {
                            String text = item.getText_item().getText();
                            System.out.println("\n[微信] " + fromUser + ": " + text);
                            client.sendText(fromUser, "收到: " + text);
                        }
                        // 图片消息
                        if (item.getImage_item() != null) {
                            System.out.println("\n[微信] " + fromUser + ": [图片]");
                            client.sendText(fromUser, "收到图片 📷");
                        }
                    } catch (IOException e) {
                        log.error("回复消息失败: to={}", fromUser, e);
                    }
                }
            }
        }
    }

    /**
     * 启动消息轮询线程（登录成功后调用）
     */
    private void startPolling() {
        if (running) {
            log.warn("消息轮询已在运行中");
            return;
        }
        running = true;
        pollingThread = Thread.ofVirtual()
                .name("ilink-polling")
                .start(() -> {
                    log.info("消息轮询线程启动");
                    while (running && loggedIn) {
                        try {
                            // getUpdates() 会触发 onMessage 回调，回调中已处理消息
                            // 这里只需调用，不需要再手动 handleMessages
                            client.getUpdates();
                            Thread.sleep(2000); // 每 2 秒拉一次
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        } catch (IOException e) {
                            log.error("轮询消息异常", e);
                            try {
                                Thread.sleep(5000); // 出错后等 5 秒再试
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        }
                    }
                    log.info("消息轮询线程停止");
                });
        System.out.println("[iLink] 消息监听已启动，等待接收消息...");
    }

    private void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }

    @PreDestroy
    public void destroy() {
        stopPolling();
        if (client != null) {
            try {
                client.close();
                log.info("ILinkClient 已关闭");
            } catch (Exception e) {
                log.error("关闭 ILinkClient 异常", e);
            }
        }
    }
}
