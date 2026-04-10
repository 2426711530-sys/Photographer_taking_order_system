package com.yhd.order_taking_system.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 高德地图API工具类
 */
@Component
public class AmapUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(AmapUtils.class);
    
    // 高德地图Web服务API Key
    @Value("${amap.key:7258eb90c580fd8a1eb2f1caf0e6cdae}")
    private String amapKey;
    
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 根据经纬度获取位置信息
     * @param longitude 经度
     * @param latitude 纬度
     * @return 位置描述信息
     */
    public String getLocationByCoordinates(Double longitude, Double latitude) {
        if (longitude == null || latitude == null) {
            return null;
        }
        
        try {
            // 构建请求URL
            String url = String.format(
                "https://restapi.amap.com/v3/geocode/regeo?key=%s&location=%f,%f&extensions=base&output=json",
                amapKey, longitude, latitude
            );
            
            // 发送HTTP请求
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .header("User-Agent", "OrderTakingSystem/1.0")
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            // 检查响应状态
            if (response.statusCode() != 200) {
                logger.error("高德地图API请求失败，状态码: {}", response.statusCode());
                return null;
            }
            
            // 解析JSON响应
            JsonNode rootNode = objectMapper.readTree(response.body());
            String status = rootNode.path("status").asText();
            
            if (!"1".equals(status)) {
                String info = rootNode.path("info").asText();
                logger.error("高德地图API返回错误，info: {}", info);
                return null;
            }
            
            // 提取地址信息
            JsonNode regeocodeNode = rootNode.path("regeocode");
            if (regeocodeNode.isMissingNode()) {
                logger.error("高德地图API响应中缺少regeocode节点");
                return null;
            }
            
            // 优先使用格式化地址
            String formattedAddress = regeocodeNode.path("formatted_address").asText();
            if (formattedAddress != null && !formattedAddress.isEmpty()) {
                return formattedAddress;
            }
            
            // 如果没有格式化地址，则尝试构建地址
            JsonNode addressComponentNode = regeocodeNode.path("addressComponent");
            if (!addressComponentNode.isMissingNode()) {
                StringBuilder addressBuilder = new StringBuilder();
                String province = addressComponentNode.path("province").asText();
                String city = addressComponentNode.path("city").asText();
                String district = addressComponentNode.path("district").asText();
                
                if (!province.isEmpty()) addressBuilder.append(province);
                if (!city.isEmpty() && !city.equals(province)) addressBuilder.append(city);
                if (!district.isEmpty()) addressBuilder.append(district);
                
                return addressBuilder.toString();
            }
            
            return null;
        } catch (Exception e) {
            logger.error("通过高德地图API获取位置信息时发生异常", e);
            return null;
        }
    }
}