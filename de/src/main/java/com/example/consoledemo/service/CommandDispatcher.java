package com.example.consoledemo.service;

import com.example.consoledemo.constants.CommandConstants;
import com.example.consoledemo.service.impl.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 命令分发器 — 解析输入，路由到对应的处理器
 */
@Service
@RequiredArgsConstructor
public class CommandDispatcher {

    private final CommandService commandService;
    private final WeatherService weatherService;
    private final ILinkBotService ilinkBotService;

    /**
     * @return true 继续，false 退出程序
     */
    public boolean dispatch(String input) {
        var parts = input.split("\\s+", 2);
        var cmd = parts[0].toLowerCase();
        var arg = parts.length > 1 ? parts[1].trim() : "";

        return switch (cmd) {
            case CommandConstants.EXIT -> {
                System.out.println("再见！");
                yield false;
            }
            case CommandConstants.ILINK -> {
                handleIlink(arg);
                yield true;
            }
            case CommandConstants.WEATHER -> {
                weatherService.queryWeather(arg);
                yield true;
            }
            default -> {
                if (commandService.handleBasicCommand(cmd)) {
                    yield true;
                }
                System.out.println("未知命令: " + cmd + "（输入 help 查看可用命令）");
                yield true;
            }
        };
    }

    private void handleIlink(String arg) {
        switch (arg.toLowerCase()) {
            case "login" -> {
                System.out.println("正在获取登录二维码...");
                String qr = ilinkBotService.login();
                System.out.println("\n请将以下内容生成二维码，用微信扫描：\n");
                System.out.println(qr);
                System.out.println("\n[提示] 复制上面内容到 https://cli.im 生成二维码");
            }
            case "status" -> System.out.println("Bot 状态: " + ilinkBotService.getStatus());
            default -> System.out.println("用法: ilink login | ilink status");
        }
    }
}
