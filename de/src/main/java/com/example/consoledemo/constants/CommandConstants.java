package com.example.consoledemo.constants;

public class CommandConstants {
    public static final String HELP = "help";
    public static final String VERSION = "version";
    public static final String STATUS = "status";
    public static final String EXIT = "exit";
    public static final String WEATHER = "weather";
    public static final String ILINK = "ilink";

    public static final String HELP_MESSAGE = """
            可用命令:
             help - 显示帮助信息
             version - 显示版本
             status - 显示程序状态
             weather [城市名] - 查询天气 (e.g. weather 北京)
             ilink login - 微信扫码登录 Bot
             ilink status - 查看 Bot 状态
             exit - 退出程序""";

    public static final String VERSION_INFO = "Console Demo v1.2.0 (iLink ClawBot 版)";
}
