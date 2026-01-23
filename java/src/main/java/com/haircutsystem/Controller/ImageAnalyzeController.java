package com.haircutsystem.Controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Utils.BaiduFaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图片分析控制器（使用百度云人脸识别）
 */
@Slf4j
@RestController
@RequestMapping("/image-analyze")
public class ImageAnalyzeController {

    @Autowired
    private BaiduFaceUtils baiduFaceUtils;
    
    @Autowired
    private com.haircutsystem.Utils.AITextGenerateUtils aiTextGenerateUtils;

    /**
     * 接收前端上传的图片并调用百度云API进行人脸分析
     */
    @PostMapping("/analyze")
    public Result analyzeFace(@RequestParam("image") MultipartFile image) {
        try {
            // 验证文件
            if (image.isEmpty()) {
                return Result.error("图片文件为空");
            }

            // 验证文件类型
            String contentType = image.getContentType();
            if (contentType == null || (!contentType.startsWith("image/"))) {
                return Result.error("文件格式不正确，请上传图片文件");
            }

            // 验证文件大小（限制10MB）
            if (image.getSize() > 10 * 1024 * 1024) {
                return Result.error("图片文件过大，请上传小于10MB的图片");
            }

            // 将图片转换为Base64
            byte[] imageBytes = image.getBytes();
            String imageBase64 = baiduFaceUtils.imageToBase64(imageBytes);

            // 调用百度云人脸检测API
            Map<String, Object> detectResult = baiduFaceUtils.detectFace(imageBase64);

            // 解析并转换返回结果，使其与前端期望的格式兼容
            Map<String, Object> formattedResult = formatBaiduResponse(detectResult);

            return Result.success(formattedResult);
        } catch (Exception e) {
            log.error("人脸分析失败", e);
            return Result.error("人脸分析失败: " + e.getMessage());
        }
    }

    /**
     * 将百度云的返回结果格式化为前端期望的格式
     */
    private Map<String, Object> formatBaiduResponse(Map<String, Object> baiduResult) {
        Map<String, Object> formatted = new HashMap<>();
        
        try {
            // 添加日志以便调试
            log.info("百度云API返回结果: {}", baiduResult);
            
            if (baiduResult == null) {
                log.warn("百度云返回结果为null");
                formatted.put("faces", new Object[0]);
                return formatted;
            }

            // 检查是否有错误
            if (baiduResult.containsKey("error_code")) {
                Integer errorCode = (Integer) baiduResult.get("error_code");
                if (errorCode != null && errorCode != 0) {
                    String errorMsg = (String) baiduResult.getOrDefault("error_msg", "未知错误");
                    log.error("百度云API返回错误: error_code={}, error_msg={}", errorCode, errorMsg);
                    formatted.put("faces", new Object[0]);
                    formatted.put("error", errorMsg);
                    return formatted;
                }
            }

            // 获取result字段，可能是Map或直接是其他类型
            Object resultObj = baiduResult.get("result");
            if (resultObj == null) {
                log.warn("百度云返回结果中没有result字段");
                formatted.put("faces", new Object[0]);
                return formatted;
            }

            // 检查result的类型
            Map<String, Object> result;
            if (resultObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> temp = (Map<String, Object>) resultObj;
                result = temp;
            } else {
                log.error("result字段类型不正确，期望Map，实际: {}", resultObj.getClass().getName());
                formatted.put("faces", new Object[0]);
                return formatted;
            }

            // 获取face_list
            Object faceListObj = result.get("face_list");
            if (faceListObj == null) {
                log.warn("result中没有face_list字段");
                formatted.put("faces", new Object[0]);
                return formatted;
            }

            // 检查face_list的类型
            List<Map<String, Object>> faceList;
            if (faceListObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> tempList = (List<Object>) faceListObj;
                if (tempList.isEmpty()) {
                    log.warn("face_list为空");
                    formatted.put("faces", new Object[0]);
                    return formatted;
                }
                
                // 检查第一个元素是否为Map
                Object firstObj = tempList.get(0);
                if (!(firstObj instanceof Map)) {
                    log.error("face_list中的元素类型不正确，期望Map，实际: {}", firstObj.getClass().getName());
                    formatted.put("faces", new Object[0]);
                    return formatted;
                }
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> tempFaceList = (List<Map<String, Object>>) (List<?>) tempList;
                faceList = tempFaceList;
            } else {
                log.error("face_list类型不正确，期望List，实际: {}", faceListObj.getClass().getName());
                formatted.put("faces", new Object[0]);
                return formatted;
            }

            Map<String, Object> firstFace = faceList.get(0); // 取第一张人脸

            // 构建格式化的返回结果
            Map<String, Object> faceData = new HashMap<>();
            
            // 人脸位置信息（安全获取）
            Map<String, Object> location = getSafeMapValue(firstFace, "location");
            Map<String, Object> rectangle = new HashMap<>();
            if (location != null) {
                rectangle.put("width", location.get("width"));
                rectangle.put("height", location.get("height"));
                rectangle.put("left", location.get("left"));
                rectangle.put("top", location.get("top"));
            }
            faceData.put("face_rectangle", rectangle);

            // 关键点信息（百度云返回的是landmark72，需要转换格式）
            Map<String, Object> landmark = getSafeMapValue(firstFace, "landmark");
            if (landmark != null) {
                faceData.put("landmark", landmark);
            }

            // 属性信息
            Map<String, Object> attributes = new HashMap<>();
            
            // 安全地获取各个属性字段（百度云可能返回Map或直接的值）
            attributes.put("age", getSafeAttributeValue(firstFace, "age"));
            attributes.put("gender", getSafeAttributeValue(firstFace, "gender"));
            attributes.put("face_shape", getSafeAttributeValue(firstFace, "face_shape"));
            attributes.put("expression", getSafeAttributeValue(firstFace, "expression"));
            attributes.put("beauty", getSafeAttributeValue(firstFace, "beauty"));
            
            // 添加详细日志（包括原始百度云返回的gender数据）
            Object rawGender = firstFace.get("gender");
            log.info("百度云原始gender字段: {} (类型: {})", rawGender, rawGender != null ? rawGender.getClass().getName() : "null");
            log.info("解析后的属性信息 - age: {}, gender: {}, face_shape: {}", 
                    attributes.get("age"), attributes.get("gender"), attributes.get("face_shape"));
            
            // 打印完整的百度云返回的第一张人脸数据（用于调试）
            try {
                ObjectMapper mapper = new ObjectMapper();
                log.info("百度云返回的完整人脸数据: {}", mapper.writeValueAsString(firstFace));
            } catch (JsonProcessingException e) {
                log.warn("无法序列化人脸数据: {}", e.getMessage());
            }

            faceData.put("attributes", attributes);
            
            // 构建最终返回格式
            Object[] faces = new Object[]{faceData};
            formatted.put("faces", faces);
            
            // 添加百度云原始结果（用于调试）
            formatted.put("raw_result", baiduResult);

            return formatted;
        } catch (ClassCastException e) {
            log.error("类型转换异常，百度云返回数据结构可能不符合预期", e);
            log.error("异常数据: {}", baiduResult);
            formatted.put("faces", new Object[0]);
            formatted.put("error", "数据解析失败: " + e.getMessage());
            return formatted;
        } catch (Exception e) {
            log.error("格式化百度云返回结果时发生异常", e);
            formatted.put("faces", new Object[0]);
            formatted.put("error", "数据处理失败: " + e.getMessage());
            return formatted;
        }
    }

    /**
     * 安全地获取Map中的值，如果是Map类型则返回，否则返回null
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getSafeMapValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        log.warn("字段 {} 的类型不是Map，实际类型: {}", key, value.getClass().getName());
        return null;
    }

    /**
     * 安全地获取属性值，支持Map、数字、字符串等多种类型
     * 百度云API可能返回Map格式的属性（如{type: "female", probability: 0.92}），也可能直接返回值（如age=25）
     */
    private Object getSafeAttributeValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            log.debug("字段 {} 的值为null", key);
            return null;
        }
        
        // 如果是Map类型，直接返回（包含type、value、probability等字段）
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> mapValue = (Map<String, Object>) value;
            log.debug("字段 {} 是Map类型: {}", key, mapValue);
            return mapValue;
        }
        
        // 如果是数字类型（如age直接是25），包装成{value: 25}格式
        if (value instanceof Number) {
            Map<String, Object> wrapped = new HashMap<>();
            wrapped.put("value", value);
            log.debug("字段 {} 是数字类型 {}，已包装为: {}", key, value, wrapped);
            return wrapped;
        }
        
        // 如果是字符串类型，包装成{type: "xxx"}格式
        if (value instanceof String) {
            Map<String, Object> wrapped = new HashMap<>();
            wrapped.put("type", value);
            log.debug("字段 {} 是字符串类型 {}，已包装为: {}", key, value, wrapped);
            return wrapped;
        }
        
        // 其他类型，直接包装
        Map<String, Object> wrapped = new HashMap<>();
        wrapped.put("value", value);
        log.debug("字段 {} 是{}类型，已包装为: {}", key, value.getClass().getSimpleName(), wrapped);
        return wrapped;
    }

    /**
     * AI智能分析百度云返回的人脸数据并推荐发型（二段式AI架构）
     * 这个方法让AI直接分析百度云返回的原始数据，而不是使用硬编码的映射表
     * 
     * @param requestBody 包含百度云人脸数据和可选发型库的请求体
     * @return AI分析结果，包含脸型判断、推荐发型、推荐理由等
     */
    @PostMapping("/ai-analyze")
    public Result aiAnalyzeFace(@RequestBody Map<String, Object> requestBody) {
        try {
            // 获取百度云返回的人脸数据
            @SuppressWarnings("unchecked")
            Map<String, Object> baiduFaceData = (Map<String, Object>) requestBody.get("baiduFaceData");
            
            // 获取可用的发型库（前端传入所有发型数据）
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> availableHairstyles = (List<Map<String, Object>>) requestBody.get("availableHairstyles");
            
            if (baiduFaceData == null || baiduFaceData.isEmpty()) {
                return Result.error("缺少必要参数：baiduFaceData");
            }
            
            if (availableHairstyles == null || availableHairstyles.isEmpty()) {
                return Result.error("缺少必要参数：availableHairstyles");
            }
            
            log.info("开始AI智能分析人脸数据，可选发型数: {}", availableHairstyles.size());

            // 调用AI分析
            Map<String, Object> aiAnalysisResult = aiTextGenerateUtils.analyzeFaceAndRecommend(
                    baiduFaceData, availableHairstyles
            );
            
            return Result.success(aiAnalysisResult);
        } catch (Exception e) {
            log.error("AI智能分析失败", e);
            return Result.error("AI分析失败: " + e.getMessage());
        }
    }

    /**
     * AI生成发型推荐描述（保留原有接口，用于兼容）
     * @param requestBody 包含脸型、性别、年龄、发型信息等的请求体
     * @return AI生成的推荐描述
     */
    @PostMapping("/generate-recommendation")
    public Result generateRecommendation(@RequestBody Map<String, Object> requestBody) {
        try {
            String faceType = (String) requestBody.get("faceType");
            String gender = (String) requestBody.get("gender");
            Integer age = requestBody.get("age") != null ? 
                    (requestBody.get("age") instanceof Integer ? (Integer) requestBody.get("age") : 
                     Integer.valueOf(requestBody.get("age").toString())) : 25;
            Double beauty = requestBody.get("beauty") != null ? 
                    (requestBody.get("beauty") instanceof Number ? 
                     ((Number) requestBody.get("beauty")).doubleValue() : null) : null;
            String expression = (String) requestBody.get("expression");
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> hairstyles = (List<Map<String, Object>>) requestBody.get("hairstyles");
            
            if (faceType == null || gender == null || hairstyles == null || hairstyles.isEmpty()) {
                return Result.error("缺少必要参数：faceType, gender, hairstyles");
            }
            
            log.info("生成AI推荐描述 - 脸型: {}, 性别: {}, 年龄: {}, 发型数: {}", 
                    faceType, gender, age, hairstyles.size());
            
            String aiDescription = aiTextGenerateUtils.generateHairstyleRecommendation(
                    faceType, gender, age, beauty, expression, hairstyles
            );
            
            Map<String, Object> result = new HashMap<>();
            result.put("description", aiDescription);
            result.put("faceType", faceType);
            result.put("gender", gender);
            result.put("age", age);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI生成推荐描述失败", e);
            return Result.error("AI生成失败: " + e.getMessage());
        }
    }
}
