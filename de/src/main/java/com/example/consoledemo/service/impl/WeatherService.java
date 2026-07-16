package com.example.consoledemo.service.impl;

import com.example.consoledemo.exception.ApiCallException;
import com.example.consoledemo.exception.BusinessException;
import com.example.consoledemo.model.LiveWeather;
import com.example.consoledemo.model.WeatherResponse;
import jakarta.annotation.PostConstruct;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Slf4j
@ConfigurationProperties(prefix = "app.weather")
public class WeatherService {

    private final RestTemplate restTemplate;

    @Setter
    private String apiKey;

    @Setter
    private String url;

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostConstruct
    public void init() {
        String masked = apiKey.length() > 8
                ? apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4)
                : "****";
        log.info("WeatherService 初始化: url={}, apiKey={}", url, masked);
    }

    /**
     * 查询指定城市的天气
     *
     * @param cityName 城市名称（中文）或 adcode（如 110000）
     */
    public void queryWeather(String cityName) {
        // 1. 参数校验
        if (cityName == null || cityName.isBlank()) {
            throw new BusinessException("城市名不能为空，请使用格式: weather 北京");
        }

        // 2. 构建请求 URL（city 参数不编码，高德 API 可直接处理中文）
        String requestUrl = String.format("%s?city=%s&key=%s&extensions=base",
                url, cityName, apiKey);

        log.info("请求天气: city={}", cityName);
        log.info("完整请求URL: {}?city={}&key={}&extensions=base", url, cityName, apiKey.substring(0, 4) + "****");

        try {
            // 3. 发起 HTTP 请求 — 先用 String 接收，方便调试
            ResponseEntity<String> rawResponse =
                    restTemplate.getForEntity(requestUrl, String.class);

            String rawBody = rawResponse.getBody();
            log.info("API 原始返回: {}", rawBody);

            // 4. 解析 JSON
            tools.jackson.databind.ObjectMapper mapper = new tools.jackson.databind.ObjectMapper();
            WeatherResponse weatherResponse = mapper.readValue(rawBody, WeatherResponse.class);

            // 5. 校验响应
            if (!"1".equals(weatherResponse.getStatus())) {
                String info = weatherResponse.getInfo() != null ? weatherResponse.getInfo() : "未知错误";
                throw new ApiCallException("天气API调用失败: " + info);
            }

            // 6. 解析并展示结果
            List<LiveWeather> lives = weatherResponse.getLives();
            if (lives == null || lives.isEmpty()) {
                System.out.println("未找到城市 [" + cityName + "] 的天气信息。");
                System.out.println("[调试] API返回: " + rawBody);
                System.out.println("[提示] 1. 检查高德控制台是否开通了「天气查询」API");
                System.out.println("[提示] 2. 尝试浏览器打开: " + requestUrl.replace(apiKey, "你的KEY"));
                System.out.println("[提示] 3. 尝试用 adcode 查询: weather 110000 (北京)");
                return;
            }

            printWeather(lives.get(0));

        } catch (RestClientException e) {
            log.error("调用天气API网络异常: city={}", cityName, e);
            throw new ApiCallException("网络请求失败，请检查网络连接后重试", e);
        } catch (Exception e) {
            log.error("天气API响应解析失败: city={}", cityName, e);
            throw new ApiCallException("天气数据解析失败: " + e.getMessage(), e);
        }
    }

    private void printWeather(LiveWeather live) {
        System.out.println("\n===== 天气查询结果 =====");
        System.out.println("城市: " + live.getCity());
        System.out.println("省份: " + live.getProvince());
        System.out.println("天气: " + live.getWeather());
        System.out.println("温度: " + live.getTemperature() + "℃");
        System.out.println("湿度: " + live.getHumidity() + "%");
        System.out.println("发布时间: " + live.getReporttime());
        System.out.println("========================\n");
    }
}
