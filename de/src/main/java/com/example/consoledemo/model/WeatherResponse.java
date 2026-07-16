package com.example.consoledemo.model;

import lombok.Data;

import java.util.List;

@Data
public class WeatherResponse {
    private String status; // 返回状态 1=成功
    private String info;   // 返回信息
    private List<LiveWeather> lives; // 实况天气数据
}
