package com.example.consoledemo.runner;

import com.example.consoledemo.service.CommandDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * 控制台 I/O 循环 — 只负责读取输入、调用分发、打印异常
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConsoleRunner implements CommandLineRunner {

    private final CommandDispatcher dispatcher;

    @Override
    public void run(String... args) {
        log.info("Console Demo 启动成功！");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            printBanner();

            while (true) {
                System.out.print("> ");
                String input = reader.readLine();

                if (input == null) {
                    System.out.println("\n再见！");
                    break;
                }

                input = input.trim();
                if (input.isEmpty()) {
                    continue;
                }

                try {
                    if (!dispatcher.dispatch(input)) {
                        break;
                    }
                } catch (Exception e) {
                    System.err.println("[错误] " + e.getMessage());
                    log.error("命令执行异常: input={}", input, e);
                }
            }
        } catch (Exception e) {
            log.error("控制台读取异常", e);
        }

        log.info("Console Demo 已退出。");
    }

    private void printBanner() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║   Console Demo  v1.2.0       ║");
        System.out.println("║   iLink ClawBot 版           ║");
        System.out.println("║   输入 help 查看可用命令       ║");
        System.out.println("╚══════════════════════════════╝\n");
    }
}
