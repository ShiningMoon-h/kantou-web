package com.haircutsystem.Utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 百度云人脸识别工具类
 * 用于调用百度云人脸识别API进行人脸检测和分析
 */
@Slf4j
@Component
public class BaiduFaceUtils {

    private static final String ACCESS_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String FACE_DETECT_URL = "https://aip.baidubce.com/rest/2.0/face/v3/detect";
    
    @Value("${baidu.face.api-key:}")
    private String apiKey;
    
    @Value("${baidu.face.secret-key:}")
    private String secretKey;
    
    private String cachedAccessToken = null;
    private long tokenExpireTime = 0;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取百度云Access Token（带缓存）
     * @return Access Token
     */
    public String getAccessToken() {
        // 检查缓存的token是否还有效（提前5分钟刷新）
        long currentTime = System.currentTimeMillis();
        if (cachedAccessToken != null && currentTime < tokenExpireTime - 5 * 60 * 1000) {
            log.debug("使用缓存的Access Token");
            return cachedAccessToken;
        }
        
        try {
            if (apiKey == null || apiKey.trim().isEmpty() || 
                secretKey == null || secretKey.trim().isEmpty()) {
                log.error("百度云API Key或Secret Key未配置");
                throw new RuntimeException("百度云API配置不完整，请在application.yml中配置baidu.face.api-key和baidu.face.secret-key");
            }
            
            // 构建请求参数
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("grant_type", "client_credentials");
            params.add("client_id", apiKey);
            params.add("client_secret", secretKey);
            
            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                    ACCESS_TOKEN_URL, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                if (jsonNode.has("error")) {
                    String error = jsonNode.get("error").asText();
                    String errorDescription = jsonNode.has("error_description") ? 
                            jsonNode.get("error_description").asText() : "未知错误";
                    log.error("获取Access Token失败: {} - {}", error, errorDescription);
                    throw new RuntimeException("获取Access Token失败: " + errorDescription);
                }
                
                String accessToken = jsonNode.get("access_token").asText();
                int expiresIn = jsonNode.get("expires_in").asInt();
                
                // 缓存token
                cachedAccessToken = accessToken;
                tokenExpireTime = currentTime + expiresIn * 1000L;
                
                log.info("成功获取Access Token，有效期: {}秒", expiresIn);
                return accessToken;
            } else {
                log.error("获取Access Token失败，HTTP状态码: {}", response.getStatusCode());
                throw new RuntimeException("获取Access Token失败，HTTP状态码: " + response.getStatusCode());
            }
        } catch (JsonProcessingException e) {
            log.error("解析Access Token响应失败", e);
            throw new RuntimeException("解析Access Token响应失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("获取Access Token异常", e);
            throw new RuntimeException("获取Access Token异常: " + e.getMessage());
        }
    }

    /**
     * 将图片字节数组转换为Base64编码字符串
     * @param imageBytes 图片字节数组
     * @return Base64编码的字符串
     */
    public String imageToBase64(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException("图片字节数组不能为空");
        }
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    /**
     * 调用百度云人脸检测API
     * @param imageBase64 Base64编码的图片
     * @return 人脸检测结果
     */
    public Map<String, Object> detectFace(String imageBase64) {
        try {
            // 获取Access Token
            String accessToken = getAccessToken();
            
            // 构建请求URL
            String url = FACE_DETECT_URL + "?access_token=" + accessToken;
            
            // 构建请求参数
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("image", imageBase64);
            requestParams.put("image_type", "BASE64");
            requestParams.put("face_field", "age,beauty,expression,face_shape,gender,landmark72");
            requestParams.put("max_face_num", 1); // 只检测一张人脸
            
            // 转换为JSON
            String requestBody = objectMapper.writeValueAsString(requestParams);
            
            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            // 记录响应状态
            log.info("百度云API响应状态: {}", response.getStatusCode());
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // 解析响应
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                // 转换为Map返回
                @SuppressWarnings("unchecked")
                Map<String, Object> result = objectMapper.convertValue(jsonNode, Map.class);
                
                // 记录结果类型和关键字段
                log.info("百度云API返回结果类型: {}", result.getClass().getName());
                log.info("百度云API返回结果包含的键: {}", result.keySet());
                
                // 检查是否有错误
                if (result.containsKey("error_code")) {
                    Integer errorCode = (Integer) result.get("error_code");
                    if (errorCode != null && errorCode != 0) {
                        String errorMsg = (String) result.getOrDefault("error_msg", "未知错误");
                        log.error("百度云API返回错误: error_code={}, error_msg={}", errorCode, errorMsg);
                    }
                }
                
                // 记录第一张人脸的原始gender字段（用于调试）
                if (result.containsKey("result")) {
                    Object resultObj = result.get("result");
                    if (resultObj instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> resultMap = (Map<String, Object>) resultObj;
                        if (resultMap.containsKey("face_list")) {
                            Object faceListObj = resultMap.get("face_list");
                            if (faceListObj instanceof java.util.List) {
                                @SuppressWarnings("unchecked")
                                java.util.List<Object> faceList = (java.util.List<Object>) faceListObj;
                                if (!faceList.isEmpty() && faceList.get(0) instanceof Map) {
                                    @SuppressWarnings("unchecked")
                                    Map<String, Object> firstFace = (Map<String, Object>) faceList.get(0);
                                    Object rawGender = firstFace.get("gender");
                                    log.info("百度云返回的第一张人脸的原始gender字段: {} (类型: {})", 
                                            rawGender, rawGender != null ? rawGender.getClass().getName() : "null");
                                }
                            }
                        }
                    }
                }
                
                return result;
            } else {
                log.error("百度云API调用失败，HTTP状态码: {}", response.getStatusCode());
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("error_code", -1);
                errorResult.put("error_msg", "HTTP请求失败，状态码: " + response.getStatusCode());
                return errorResult;
            }
        } catch (JsonProcessingException e) {
            log.error("解析百度云API响应失败", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error_code", -1);
            errorResult.put("error_msg", "解析响应失败: " + e.getMessage());
            return errorResult;
        } catch (Exception e) {
            log.error("调用百度云人脸检测API异常", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error_code", -1);
            errorResult.put("error_msg", "API调用异常: " + e.getMessage());
            return errorResult;
        }
    }
}
