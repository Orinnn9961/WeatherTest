package com.example.consoledemo.model;

import lombok.Data;

@Data
public class LiveWeather {
    private String province;
    private String city;
    private String weather;
    private String temperature;
    private String humidity;
    private String reporttime;
}
