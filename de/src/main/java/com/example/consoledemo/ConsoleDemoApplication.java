package com.example.consoledemo;

import com.example.consoledemo.constants.CommandConstants;
import com.example.consoledemo.service.CommandService;
import com.example.consoledemo.service.impl.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.context.annotation.Bean;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@SpringBootApplication
@Slf4j
public class ConsoleDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConsoleDemoApplication.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner(
            CommandService commandService,
            WeatherService weatherService) {
        return args -> {
            log.info("Console Demo 启动成功！输入命令开始操作...");

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                System.out.println("\n╔══════════════════════════════╗");
                System.out.println("║     Console Demo  v1.0.0     ║");
                System.out.println("║   输入 help 查看可用命令      ║");
                System.out.println("╚══════════════════════════════╝\n");

                while (true) {
                    System.out.print("> ");
                    String input = reader.readLine();

                    // Ctrl+D / EOF
                    if (input == null) {
                        System.out.println("\n再见！");
                        break;
                    }

                    input = input.trim();
                    if (input.isEmpty()) {
                        continue;
                    }

                    try {
                        boolean shouldContinue = dispatchCommand(input, commandService, weatherService);
                        if (!shouldContinue) {
                            break; // exit 命令
                        }
                    } catch (Exception e) {
                        // 全局异常捕获 — 显示错误但不退出
                        System.err.println("[错误] " + e.getMessage());
                        log.error("命令执行异常: input={}", input, e);
                    }
                }
            } catch (Exception e) {
                log.error("控制台读取异常", e);
            }

            log.info("Console Demo 已退出。");
        };
    }

    /**
     * 命令分发，返回 true 继续，false 退出程序
     */
    private boolean dispatchCommand(String input,
                                    CommandService commandService,
                                    WeatherService weatherService) {
        // 分离命令和参数
        String[] parts = input.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();

        // exit 命令
        if (CommandConstants.EXIT.equals(cmd)) {
            System.out.println("再见！");
            return false;
        }

        // 基础命令 (help / version / status)
        if (commandService.handleBasicCommand(cmd)) {
            return true;
        }

        // weather 命令 — 带参数
        if (CommandConstants.WEATHER.equals(cmd)) {
            String cityName = parts.length > 1 ? parts[1].trim() : "";
            weatherService.queryWeather(cityName);
            return true;
        }

        // 未知命令
        System.out.println("未知命令: " + cmd + "（输入 help 查看可用命令）");
        return true;
    }
}
