package com.example.consoledemo.constants;

public class CommandConstants {
    public static final String HELP = "help";
    public static final String VERSION = "version";
    public static final String STATUS = "status";
    public static final String EXIT = "exit";
    public static final String WEATHER = "weather";

    // 帮助信息
    public static final String HELP_MESSAGE = "可用命令:\n" +
            " help - 显示帮助信息\n" +
            " version - 显示版本\n" +
            " status - 显示程序状态\n" +
            " weather [城市名] - 查询天气 (e.g. weather 北京)\n" +
            " exit - 退出程序";

    // 版本信息
    public static final String VERSION_INFO = "Console Demo v1.0.0";
}