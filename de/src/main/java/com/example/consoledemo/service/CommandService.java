package com.example.consoledemo.service;

import com.example.consoledemo.constants.CommandConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CommandService {

    /**
     * 处理基础命令，返回 true 表示已处理
     */
    public boolean handleBasicCommand(String command) {
        return switch (command.toLowerCase()) {
            case CommandConstants.HELP -> {
                System.out.println(CommandConstants.HELP_MESSAGE);
                yield true;
            }
            case CommandConstants.VERSION -> {
                System.out.println(CommandConstants.VERSION_INFO);
                yield true;
            }
            case CommandConstants.STATUS -> {
                System.out.println("程序运行正常，Spring Context 已加载。");
                yield true;
            }
            default -> false; // 不是基础命令
        };
    }
}
