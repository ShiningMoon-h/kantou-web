package com.haircutsystem.Utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI文本生成工具类（使用通义千问API）
 * 用于生成个性化的发型推荐描述
 */
@Slf4j
@Component
public class AITextGenerateUtils {

    private static final String QIANWEN_API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
    private static final String MODEL_NAME = "qwen-turbo"; // 通义千问Turbo模型
    
    @Value("${aliyun.qianwen.api-key:}")
    private String apiKey;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成发型推荐描述
     * @param faceType 脸型
     * @param gender 性别（Male/Female）
     * @param age 年龄
     * @param beauty 颜值评分
     * @param expression 表情
     * @param hairstyles 推荐的发型列表
     * @return AI生成的推荐描述
     */
    public String generateHairstyleRecommendation(String faceType, String gender, Integer age, 
                                                   Double beauty, String expression, 
                                                   java.util.List<Map<String, Object>> hairstyles) {
        // 检查API Key是否配置
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_QIANWEN_API_KEY")) {
            log.warn("通义千问API Key未配置，使用降级描述方案");
            return generateFallbackDescription(faceType, gender, age, hairstyles);
        }
        
        try {
            // 构建提示词
            String prompt = buildPrompt(faceType, gender, age, beauty, expression, hairstyles);
            
            // 构建请求体（通义千问API格式）
            Map<String, Object> requestBody = new HashMap<>();
            
            // 构建messages数组
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一位专业的发型设计师，擅长根据客户的脸型、性别、年龄等特征，提供个性化且专业的发型推荐和描述。语言要自然流畅，专业但易懂，可以适当使用emoji增加亲和力。");
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", messages);
            
            requestBody.put("model", MODEL_NAME);
            requestBody.put("input", input);
            
            // 构建parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("temperature", 0.7);
            parameters.put("max_tokens", 800);  // 增加token数量以支持更长的描述
            parameters.put("top_p", 0.9);
            requestBody.put("parameters", parameters);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("X-DashScope-SSE", "disable");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            log.info("调用通义千问API生成推荐描述...");
            ResponseEntity<String> response = restTemplate.exchange(
                    QIANWEN_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            // 解析响应
            log.info("通义千问API响应状态: {}", response.getStatusCode());
            String responseBody = response.getBody();
            log.debug("通义千问API响应内容: {}", responseBody);
            
            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            // 检查错误码（通义千问可能使用code字段表示状态）
            if (responseJson.has("code")) {
                String code = responseJson.get("code").asText();
                if (!"Success".equals(code) && !"200".equals(code)) {
                    String errorMsg = responseJson.has("message") ? 
                            responseJson.get("message").asText() : "未知错误";
                    log.error("通义千问API调用失败: code={}, message={}", code, errorMsg);
                    throw new RuntimeException("AI生成失败: " + errorMsg);
                }
            }

            // 提取生成的文本
            // 通义千问API返回格式：{"output":{"text":"..."},"usage":{...}}
            if (responseJson.has("output")) {
                JsonNode output = responseJson.get("output");
                
                // 方式1: 直接获取text字段（通义千问Turbo模型的标准格式）
                if (output.has("text")) {
                    String generatedText = output.get("text").asText().trim();
                    log.info("✅ AI生成描述成功（text格式），长度: {} 字符", generatedText.length());
                    return generatedText;
                }
                
                // 方式2: 通过choices数组获取（兼容其他格式）
                if (output.has("choices")) {
                    JsonNode choices = output.get("choices");
                    if (choices.isArray() && choices.size() > 0) {
                        JsonNode firstChoice = choices.get(0);
                        if (firstChoice.has("message")) {
                            JsonNode message = firstChoice.get("message");
                            if (message != null && message.has("content")) {
                                String generatedText = message.get("content").asText().trim();
                                log.info("✅ AI生成描述成功（choices格式），长度: {} 字符", generatedText.length());
                                return generatedText;
                            }
                        }
                        // 如果choices中直接包含text
                        if (firstChoice.has("text")) {
                            String generatedText = firstChoice.get("text").asText().trim();
                            log.info("✅ AI生成描述成功（choices.text格式），长度: {} 字符", generatedText.length());
                            return generatedText;
                        }
                    }
                }
            }
            
            // 备用方式: 直接获取text字段（根级别）
            if (responseJson.has("text")) {
                String generatedText = responseJson.get("text").asText().trim();
                log.info("✅ AI生成描述成功（根级别text格式），长度: {} 字符", generatedText.length());
                return generatedText;
            }

            log.error("AI API返回格式异常，无法找到text或content字段。响应: {}", responseBody);
            throw new RuntimeException("AI API返回格式异常，无法解析生成内容");
        } catch (Exception e) {
            log.error("AI文本生成异常", e);
            // 如果AI生成失败，返回默认描述
            return generateFallbackDescription(faceType, gender, age, hairstyles);
        }
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String faceType, String gender, Integer age, Double beauty, 
                              String expression, java.util.List<Map<String, Object>> hairstyles) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为一位客户生成专业的发型推荐描述。\n\n");
        prompt.append("客户特征：\n");
        prompt.append("- 脸型：").append(faceType).append("\n");
        prompt.append("- 性别：").append(gender.equals("Male") ? "男性" : "女性").append("\n");
        prompt.append("- 年龄：").append(age).append("岁\n");
        if (beauty != null && beauty > 0) {
            prompt.append("- 颜值评分：").append(String.format("%.1f", beauty)).append("分\n");
        }
        if (expression != null && !expression.equals("未识别")) {
            prompt.append("- 表情状态：").append(expression).append("\n");
        }
        
        prompt.append("\n推荐发型：\n");
        for (int i = 0; i < hairstyles.size(); i++) {
            Map<String, Object> style = hairstyles.get(i);
            prompt.append(i + 1).append(". ").append(style.get("name")).append("\n");
            prompt.append("   特点：").append(style.get("description")).append("\n");
        }
        
        prompt.append("\n请生成一段专业、友好、个性化的发型推荐描述（200-400字），要求如下：\n");
        prompt.append("1. 开头：对客户脸型特点的简要分析（50-80字）\n");
        prompt.append("2. 主体：详细说明每个推荐发型的优势、适用场景和设计理念（每个发型60-100字）\n");
        prompt.append("3. 结尾：提供专业的造型建议和护理小贴士（50-80字）\n");
        prompt.append("\n格式要求：\n");
        prompt.append("- 使用自然流畅的中文，专业但易懂\n");
        prompt.append("- 适当使用emoji增加亲和力（🌟💡✨💇等）\n");
        prompt.append("- 突出个性化推荐的理由\n");
        prompt.append("- 语气要友好、专业、有说服力\n");
        prompt.append("- 每个推荐发型用【】或数字标号区分\n");
        
        return prompt.toString();
    }

    /**
     * 智能分析人脸特征并推荐发型（使用AI直接分析百度云返回的原始数据）
     * 这个方法替代了硬编码的映射表，让AI根据置信度和特征做出智能判断
     * 
     * @param faceAttributes 百度云返回的人脸属性（包含置信度）
     * @param availableHairstyles 所有可用的发型列表（供AI选择）
     * @return AI分析结果，包含推荐的发型名称列表和详细描述
     */
    public Map<String, Object> intelligentAnalyzeAndRecommend(
            Map<String, Object> faceAttributes, 
            List<Map<String, Object>> availableHairstyles) {
        
        // 检查API Key
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_QIANWEN_API_KEY")) {
            log.warn("通义千问API Key未配置，使用降级方案");
            return generateFallbackRecommendation(faceAttributes, availableHairstyles);
        }
        
        try {
            // 构建智能分析提示词
            String prompt = buildIntelligentAnalysisPrompt(faceAttributes, availableHairstyles);
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一位经验丰富的专业发型设计师，擅长根据人脸识别系统的分析结果（包括置信度）进行综合判断，给出个性化的发型推荐。你能够理解不确定性，并基于概率做出合理的推荐决策。");
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", messages);
            
            requestBody.put("model", MODEL_NAME);
            requestBody.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("temperature", 0.7);
            parameters.put("max_tokens", 1000);
            parameters.put("top_p", 0.9);
            requestBody.put("parameters", parameters);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("X-DashScope-SSE", "disable");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            log.info("调用AI进行智能分析和推荐...");
            ResponseEntity<String> response = restTemplate.exchange(
                    QIANWEN_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            String responseBody = response.getBody();
            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            if (responseJson.has("code")) {
                String code = responseJson.get("code").asText();
                if (!"Success".equals(code) && !"200".equals(code)) {
                    String errorMsg = responseJson.has("message") ? 
                            responseJson.get("message").asText() : "未知错误";
                    log.error("AI分析失败: {}", errorMsg);
                    throw new RuntimeException("AI分析失败: " + errorMsg);
                }
            }

            // 提取AI返回的文本
            String aiResponse = "";
            if (responseJson.has("output") && responseJson.get("output").has("text")) {
                aiResponse = responseJson.get("output").get("text").asText().trim();
            } else if (responseJson.has("text")) {
                aiResponse = responseJson.get("text").asText().trim();
            }
            
            if (aiResponse.isEmpty()) {
                throw new RuntimeException("AI未返回有效内容");
            }
            
            log.info("✅ AI智能分析完成，响应长度: {} 字符", aiResponse.length());
            
            // 解析AI返回的JSON格式结果
            return parseAIRecommendationResponse(aiResponse, availableHairstyles);
            
        } catch (Exception e) {
            log.error("AI智能分析异常", e);
            return generateFallbackRecommendation(faceAttributes, availableHairstyles);
        }
    }

    /**
     * 构建智能分析提示词（关键：让AI理解置信度和不确定性）
     */
    private String buildIntelligentAnalysisPrompt(
            Map<String, Object> faceAttributes, 
            List<Map<String, Object>> availableHairstyles) {
        
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一名专业的发型设计顾问。以下是用户的人脸识别分析结果（由百度云人脸识别API提供，包含置信度信息）：\n\n");
        
        // 提取并格式化属性信息
        prompt.append("【人脸识别结果】\n");
        
        // 性别
        Object genderObj = faceAttributes.get("gender");
        if (genderObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> genderMap = (Map<String, Object>) genderObj;
            Object genderType = genderMap.get("type");
            Object genderProb = genderMap.get("probability");
            prompt.append("- 性别：").append(genderType)
                  .append("（置信度：").append(formatProbability(genderProb)).append("）\n");
        }
        
        // 年龄
        Object ageObj = faceAttributes.get("age");
        if (ageObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> ageMap = (Map<String, Object>) ageObj;
            Object ageValue = ageMap.get("value");
            if (ageValue != null) {
                prompt.append("- 年龄：").append(ageValue).append("岁\n");
            }
        } else if (ageObj instanceof Number) {
            prompt.append("- 年龄：").append(ageObj).append("岁\n");
        }
        
        // 脸型（重点：包含置信度）
        Object faceShapeObj = faceAttributes.get("face_shape");
        if (faceShapeObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> faceShapeMap = (Map<String, Object>) faceShapeObj;
            Object faceType = faceShapeMap.get("type");
            Object faceProb = faceShapeMap.get("probability");
            prompt.append("- 脸型倾向：").append(faceType)
                  .append("（置信度：").append(formatProbability(faceProb)).append("）\n");
            prompt.append("  注意：如果置信度较低（<0.7），该脸型判断可能不够准确，请综合考虑其他特征。\n");
        }
        
        // 颜值
        Object beautyObj = faceAttributes.get("beauty");
        if (beautyObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> beautyMap = (Map<String, Object>) beautyObj;
            Object beautyValue = beautyMap.get("value");
            if (beautyValue != null) {
                prompt.append("- 颜值评分：").append(String.format("%.1f", 
                    beautyValue instanceof Number ? ((Number)beautyValue).doubleValue() : 0)).append("分\n");
            }
        } else if (beautyObj instanceof Number) {
            prompt.append("- 颜值评分：").append(String.format("%.1f", 
                ((Number)beautyObj).doubleValue())).append("分\n");
        }
        
        // 表情
        Object expressionObj = faceAttributes.get("expression");
        if (expressionObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> exprMap = (Map<String, Object>) expressionObj;
            Object exprType = exprMap.get("type");
            if (exprType != null && !exprType.toString().equals("none")) {
                prompt.append("- 表情状态：").append(exprType).append("\n");
            }
        }
        
        prompt.append("\n【可选发型库】\n");
        prompt.append("以下是系统中可用的发型选项，请根据分析结果从中选择2-3款最适合的：\n");
        for (int i = 0; i < availableHairstyles.size(); i++) {
            Map<String, Object> style = availableHairstyles.get(i);
            prompt.append(i + 1).append(". ").append(style.get("name"))
                  .append(" - ").append(style.get("description"))
                  .append("（适合：").append(style.get("suitableFor")).append("）\n");
        }
        
        prompt.append("\n【你的任务】\n");
        prompt.append("请基于以上人脸识别结果，进行综合分析并给出专业推荐。要求：\n");
        prompt.append("1. 综合考虑所有特征，不要仅依赖单一特征（特别是置信度较低的特征）\n");
        prompt.append("2. 从可选发型库中选择2-3款最适合的发型\n");
        prompt.append("3. 为每款发型说明推荐理由\n");
        prompt.append("4. 如果脸型置信度较低，可以推测可能的其他脸型特征并给出建议\n");
        prompt.append("5. 考虑年龄、性别等因素，给出个性化的建议\n\n");
        prompt.append("请以JSON格式返回结果：\n");
        prompt.append("{\n");
        prompt.append("  \"faceAnalysis\": \"对用户脸型特征的综合分析（考虑置信度）\",\n");
        prompt.append("  \"recommendedHairstyleNames\": [\"发型1名称\", \"发型2名称\", \"发型3名称\"],\n");
        prompt.append("  \"recommendations\": [\n");
        prompt.append("    {\"name\": \"发型名称\", \"reason\": \"推荐理由\"},\n");
        prompt.append("    {\"name\": \"发型名称\", \"reason\": \"推荐理由\"}\n");
        prompt.append("  ],\n");
        prompt.append("  \"generalAdvice\": \"整体造型建议和注意事项\"\n");
        prompt.append("}\n");
        prompt.append("\n请确保返回的JSON格式正确，发型名称必须从可选发型库中选择。");
        
        return prompt.toString();
    }

    /**
     * 格式化概率值
     */
    private String formatProbability(Object prob) {
        if (prob == null) return "未知";
        if (prob instanceof Number) {
            double p = ((Number) prob).doubleValue();
            return String.format("%.0f%%", p * 100);
        }
        return prob.toString();
    }

    /**
     * 解析AI返回的JSON格式推荐结果
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseAIRecommendationResponse(
            String aiResponse, 
            java.util.List<Map<String, Object>> availableHairstyles) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 尝试提取JSON部分（AI可能返回带Markdown格式的JSON）
            String jsonStr = aiResponse;
            int jsonStart = jsonStr.indexOf("{");
            int jsonEnd = jsonStr.lastIndexOf("}") + 1;
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonStr = jsonStr.substring(jsonStart, jsonEnd);
            }
            
            JsonNode jsonNode = objectMapper.readTree(jsonStr);
            
            // 提取分析结果
            String faceAnalysis = jsonNode.has("faceAnalysis") ? 
                    jsonNode.get("faceAnalysis").asText() : "";
            
            // 提取推荐的发型名称列表
            List<String> recommendedNames = new ArrayList<>();
            if (jsonNode.has("recommendedHairstyleNames")) {
                JsonNode namesNode = jsonNode.get("recommendedHairstyleNames");
                if (namesNode.isArray()) {
                    for (JsonNode nameNode : namesNode) {
                        recommendedNames.add(nameNode.asText());
                    }
                }
            }
            
            // 提取推荐详情
            List<Map<String, String>> recommendations = new ArrayList<>();
            if (jsonNode.has("recommendations")) {
                JsonNode recsNode = jsonNode.get("recommendations");
                if (recsNode.isArray()) {
                    for (JsonNode recNode : recsNode) {
                        Map<String, String> rec = new HashMap<>();
                        if (recNode.has("name")) {
                            rec.put("name", recNode.get("name").asText());
                        }
                        if (recNode.has("reason")) {
                            rec.put("reason", recNode.get("reason").asText());
                        }
                        recommendations.add(rec);
                    }
                }
            }
            
            // 提取整体建议
            String generalAdvice = jsonNode.has("generalAdvice") ? 
                    jsonNode.get("generalAdvice").asText() : "";
            
            // 根据AI推荐的发型名称，从可用发型库中匹配对应的发型对象
            List<Map<String, Object>> matchedHairstyles = new ArrayList<>();
            for (String name : recommendedNames) {
                for (Map<String, Object> style : availableHairstyles) {
                    if (style.get("name").toString().contains(name) || 
                        name.contains(style.get("name").toString())) {
                        matchedHairstyles.add(style);
                        break;
                    }
                }
            }
            
            // 如果AI推荐的发型没有完全匹配，至少返回第一个可用发型
            if (matchedHairstyles.isEmpty() && !availableHairstyles.isEmpty()) {
                matchedHairstyles.add(availableHairstyles.get(0));
                log.warn("AI推荐的发型名称无法匹配，使用默认发型");
            }
            
            result.put("faceAnalysis", faceAnalysis);
            result.put("recommendedHairstyleNames", recommendedNames);
            result.put("recommendations", recommendations);
            result.put("generalAdvice", generalAdvice);
            result.put("matchedHairstyles", matchedHairstyles);
            result.put("fullResponse", aiResponse);  // 保存完整响应用于调试
            
            log.info("✅ AI推荐解析完成，推荐发型数: {}", matchedHairstyles.size());
            
        } catch (Exception e) {
            log.error("解析AI返回的JSON失败，尝试直接返回文本描述", e);
            // 如果JSON解析失败，返回文本描述
            result.put("faceAnalysis", "");
            result.put("recommendedHairstyleNames", new java.util.ArrayList<>());
            result.put("recommendations", new java.util.ArrayList<>());
            result.put("generalAdvice", aiResponse);
            result.put("matchedHairstyles", availableHairstyles.isEmpty() ? 
                    new java.util.ArrayList<>() : 
                    java.util.Arrays.asList(availableHairstyles.get(0)));
            result.put("fullResponse", aiResponse);
        }
        
        return result;
    }

    /**
     * 降级方案：当AI不可用时使用简单规则
     */
    private Map<String, Object> generateFallbackRecommendation(
            Map<String, Object> faceAttributes,
            List<Map<String, Object>> availableHairstyles) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("faceAnalysis", "基于人脸识别结果的分析");
        result.put("recommendedHairstyleNames", new ArrayList<>());
        result.put("recommendations", new ArrayList<>());
        result.put("generalAdvice", "建议咨询专业发型师获取个性化建议");
        
        // 至少返回第一个可用发型
        if (!availableHairstyles.isEmpty()) {
            result.put("matchedHairstyles", java.util.Arrays.asList(availableHairstyles.get(0)));
        } else {
            result.put("matchedHairstyles", new ArrayList<>());
        }
        
        return result;
    }

    /**
     * AI智能分析百度云返回的人脸数据，并给出发型推荐
     * 这是二段式AI架构：百度云识别 → AI分析推荐
     * 
     * @param baiduFaceData 百度云返回的人脸分析数据（包含age, gender, face_shape, beauty等）
     * @param availableHairstyles 可用的发型数据库（用于AI选择匹配的发型）
     * @return AI分析结果，包含脸型判断、推荐发型、推荐理由等
     */
    public Map<String, Object> analyzeFaceAndRecommend(Map<String, Object> baiduFaceData, 
                                                        java.util.List<Map<String, Object>> availableHairstyles) {
        // 检查API Key是否配置
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_QIANWEN_API_KEY")) {
            log.warn("通义千问API Key未配置，使用降级分析方案");
            return generateFallbackAnalysis(baiduFaceData, availableHairstyles);
        }
        
        try {
            // 构建AI分析提示词
            String prompt = buildAnalysisPrompt(baiduFaceData, availableHairstyles);
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            java.util.List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一名专业的发型设计顾问，擅长根据人脸分析数据（包括脸型、性别、年龄、颜值等）给出个性化的发型推荐。你需要分析人脸特征，判断最适合的脸型分类，并推荐2-3款发型，给出详细的推荐理由。");
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            Map<String, Object> input = new HashMap<>();
            input.put("messages", messages);
            
            requestBody.put("model", MODEL_NAME);
            requestBody.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("temperature", 0.7);
            parameters.put("max_tokens", 1500);
            parameters.put("top_p", 0.9);
            requestBody.put("parameters", parameters);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("X-DashScope-SSE", "disable");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            log.info("调用AI分析百度云人脸数据并推荐发型...");
            ResponseEntity<String> response = restTemplate.exchange(
                    QIANWEN_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            // 解析响应
            log.info("AI分析API响应状态: {}", response.getStatusCode());
            String responseBody = response.getBody();
            log.debug("AI分析API响应内容: {}", responseBody);
            
            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            // 检查错误码
            if (responseJson.has("code")) {
                String code = responseJson.get("code").asText();
                if (!"Success".equals(code) && !"200".equals(code)) {
                    String errorMsg = responseJson.has("message") ? 
                            responseJson.get("message").asText() : "未知错误";
                    log.error("AI分析API调用失败: code={}, message={}", code, errorMsg);
                    throw new RuntimeException("AI分析失败: " + errorMsg);
                }
            }

            // 提取生成的文本
            String aiResponseText = null;
            if (responseJson.has("output")) {
                JsonNode output = responseJson.get("output");
                if (output.has("text")) {
                    aiResponseText = output.get("text").asText().trim();
                } else if (output.has("choices")) {
                    JsonNode choices = output.get("choices");
                    if (choices.isArray() && choices.size() > 0) {
                        JsonNode firstChoice = choices.get(0);
                        if (firstChoice.has("message") && firstChoice.get("message").has("content")) {
                            aiResponseText = firstChoice.get("message").get("content").asText().trim();
                        }
                    }
                }
            }
            
            if (aiResponseText == null || aiResponseText.isEmpty()) {
                log.error("AI未返回有效内容");
                throw new RuntimeException("AI分析返回格式异常");
            }
            
            log.info("✅ AI分析成功，响应长度: {} 字符", aiResponseText.length());
            
            // 尝试解析JSON格式的响应
            Map<String, Object> analysisResult = parseAIResponse(aiResponseText);
            
            return analysisResult;
        } catch (Exception e) {
            log.error("AI分析人脸数据异常", e);
            // 如果AI分析失败，返回降级方案
            return generateFallbackAnalysis(baiduFaceData, availableHairstyles);
        }
    }

    /**
     * 构建AI分析提示词
     */
    private String buildAnalysisPrompt(Map<String, Object> baiduFaceData, 
                                      java.util.List<Map<String, Object>> availableHairstyles) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请分析以下人脸识别数据，并给出专业的发型推荐。\n\n");
        
        prompt.append("【人脸分析数据】\n");
        
        // 提取并格式化数据
        Object ageObj = baiduFaceData.get("age");
        if (ageObj != null) {
            int age = ageObj instanceof Number ? ((Number) ageObj).intValue() : 
                     (ageObj instanceof Map ? ((Number) ((Map<?, ?>) ageObj).get("value")).intValue() : 22);
            prompt.append("- 年龄：").append(age).append("岁\n");
        }
        
        Object genderObj = baiduFaceData.get("gender");
        if (genderObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> genderMap = (Map<String, Object>) genderObj;
            Object genderType = genderMap.get("type");
            Object genderProb = genderMap.get("probability");
            if (genderType != null) {
                String genderStr = genderType.toString().toLowerCase();
                String genderText = genderStr.equals("female") ? "女性" : "男性";
                prompt.append("- 性别：").append(genderText);
                if (genderProb != null) {
                    prompt.append("（置信度：").append(String.format("%.0f%%", ((Number) genderProb).doubleValue() * 100)).append("）");
                }
                prompt.append("\n");
            }
        }
        
        Object faceShapeObj = baiduFaceData.get("face_shape");
        if (faceShapeObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> faceShapeMap = (Map<String, Object>) faceShapeObj;
            Object faceType = faceShapeMap.get("type");
            Object faceProb = faceShapeMap.get("probability");
            if (faceType != null) {
                prompt.append("- 脸型识别：").append(faceType);
                if (faceProb != null) {
                    double prob = ((Number) faceProb).doubleValue();
                    prompt.append("（置信度：").append(String.format("%.0f%%", prob * 100)).append("）");
                }
                prompt.append("\n");
            }
        }
        
        Object beautyObj = baiduFaceData.get("beauty");
        if (beautyObj != null) {
            double beauty = beautyObj instanceof Number ? ((Number) beautyObj).doubleValue() :
                           (beautyObj instanceof Map ? ((Number) ((Map<?, ?>) beautyObj).get("value")).doubleValue() : 0);
            prompt.append("- 颜值评分：").append(String.format("%.1f", beauty)).append("分\n");
        }
        
        Object expressionObj = baiduFaceData.get("expression");
        if (expressionObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> exprMap = (Map<String, Object>) expressionObj;
            Object exprType = exprMap.get("type");
            if (exprType != null && !exprType.toString().equals("none")) {
                prompt.append("- 表情：").append(exprType).append("\n");
            }
        }
        
        prompt.append("\n【可选发型库】\n");
        for (int i = 0; i < availableHairstyles.size() && i < 10; i++) {
            Map<String, Object> style = availableHairstyles.get(i);
            prompt.append(i + 1).append(". ").append(style.get("name")).append("\n");
            prompt.append("   特点：").append(style.get("description")).append("\n");
            prompt.append("   适合：").append(style.get("suitableFor")).append("\n");
        }
        
        prompt.append("\n【任务要求】\n");
        prompt.append("请根据以上人脸分析数据，完成以下任务：\n");
        prompt.append("1. **脸型判断**：综合考虑脸型识别结果和置信度，给出最终的脸型判断（可能是标准脸型，也可能是混合脸型，如\"偏圆的心形脸\"）\n");
        prompt.append("2. **推荐发型**：从可选发型库中选择2-3款最适合的发型（给出发型名称）\n");
        prompt.append("3. **推荐理由**：为每款推荐发型给出详细的推荐理由（50-100字）\n");
        prompt.append("4. **整体建议**：给出整体的发型设计建议（100-150字）\n");
        prompt.append("\n【输出格式】\n");
        prompt.append("请以JSON格式输出，格式如下：\n");
        prompt.append("{\n");
        prompt.append("  \"faceType\": \"最终判断的脸型（中文）\",\n");
        prompt.append("  \"faceTypeConfidence\": 置信度（0-100的整数）,\n");
        prompt.append("  \"faceTypeReason\": \"脸型判断的理由\",\n");
        prompt.append("  \"recommendedHairstyles\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"发型名称（必须与可选发型库中的名称完全一致）\",\n");
        prompt.append("      \"reason\": \"推荐理由\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"overallAdvice\": \"整体发型设计建议\"\n");
        prompt.append("}\n");
        prompt.append("\n注意：recommendedHairstyles中的name字段必须与可选发型库中的名称完全一致，以便系统匹配图片。");
        
        return prompt.toString();
    }

    /**
     * 解析AI返回的JSON响应
     */
    private Map<String, Object> parseAIResponse(String aiResponseText) {
        try {
            // 尝试提取JSON部分（AI可能返回带markdown代码块的JSON）
            String jsonText = aiResponseText;
            
            // 如果包含```json或```代码块，提取其中的JSON
            if (jsonText.contains("```json")) {
                int start = jsonText.indexOf("```json") + 7;
                int end = jsonText.indexOf("```", start);
                if (end > start) {
                    jsonText = jsonText.substring(start, end).trim();
                }
            } else if (jsonText.contains("```")) {
                int start = jsonText.indexOf("```") + 3;
                int end = jsonText.indexOf("```", start);
                if (end > start) {
                    jsonText = jsonText.substring(start, end).trim();
                }
            }
            
            // 尝试解析JSON
            JsonNode jsonNode = objectMapper.readTree(jsonText);
            
            Map<String, Object> result = new HashMap<>();
            result.put("faceType", jsonNode.has("faceType") ? jsonNode.get("faceType").asText() : "未知");
            result.put("faceTypeConfidence", jsonNode.has("faceTypeConfidence") ? jsonNode.get("faceTypeConfidence").asInt() : 70);
            result.put("faceTypeReason", jsonNode.has("faceTypeReason") ? jsonNode.get("faceTypeReason").asText() : "");
            
            List<Map<String, Object>> recommendedHairstyles = new ArrayList<>();
            if (jsonNode.has("recommendedHairstyles") && jsonNode.get("recommendedHairstyles").isArray()) {
                for (JsonNode styleNode : jsonNode.get("recommendedHairstyles")) {
                    Map<String, Object> style = new HashMap<>();
                    style.put("name", styleNode.has("name") ? styleNode.get("name").asText() : "");
                    style.put("reason", styleNode.has("reason") ? styleNode.get("reason").asText() : "");
                    recommendedHairstyles.add(style);
                }
            }
            result.put("recommendedHairstyles", recommendedHairstyles);
            
            result.put("overallAdvice", jsonNode.has("overallAdvice") ? jsonNode.get("overallAdvice").asText() : "");
            
            // 如果AI返回了原始文本，也保存下来
            result.put("rawText", aiResponseText);
            
            log.info("✅ AI分析结果解析成功 - 脸型: {}, 推荐发型数: {}", 
                    result.get("faceType"), recommendedHairstyles.size());
            
            return result;
        } catch (Exception e) {
            log.warn("AI返回的不是标准JSON格式，尝试文本解析: {}", e.getMessage());
            // 如果JSON解析失败，返回文本格式的结果
            Map<String, Object> result = new HashMap<>();
            result.put("faceType", "未知");
            result.put("faceTypeConfidence", 50);
            result.put("faceTypeReason", "AI返回格式异常，无法解析");
            result.put("recommendedHairstyles", new ArrayList<>());
            result.put("overallAdvice", aiResponseText);
            result.put("rawText", aiResponseText);
            return result;
        }
    }

    /**
     * 降级分析方案（当AI不可用时）
     */
    private Map<String, Object> generateFallbackAnalysis(Map<String, Object> baiduFaceData, 
                                                          java.util.List<Map<String, Object>> availableHairstyles) {
        Map<String, Object> result = new HashMap<>();
        
        // 从百度云数据中提取基本信息
        String faceType = "未知";
        Object faceShapeObj = baiduFaceData.get("face_shape");
        if (faceShapeObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> faceShapeMap = (Map<String, Object>) faceShapeObj;
            Object type = faceShapeMap.get("type");
            if (type != null) {
                String typeStr = type.toString().toLowerCase();
                Map<String, String> faceTypeMap = Map.of(
                    "heart", "心形脸", "round", "圆脸", "oval", "椭圆脸",
                    "square", "方脸", "triangle", "心形脸", "long", "长脸"
                );
                faceType = faceTypeMap.getOrDefault(typeStr, "未知");
            }
        }
        
        result.put("faceType", faceType);
        result.put("faceTypeConfidence", 70);
        result.put("faceTypeReason", "基于百度云识别结果");
        result.put("recommendedHairstyles", availableHairstyles.isEmpty() ? new ArrayList<>() : 
                   java.util.List.of(Map.of("name", availableHairstyles.get(0).get("name").toString(), "reason", "通用推荐")));
        result.put("overallAdvice", "建议咨询专业发型师获取更详细的建议");
        
        return result;
    }

    /**
     * 如果AI生成失败，返回默认描述（降级方案）
     */
    private String generateFallbackDescription(String faceType, String gender, Integer age, 
                                               java.util.List<Map<String, Object>> hairstyles) {
        StringBuilder desc = new StringBuilder();
        desc.append("根据您的").append(faceType).append("特征");
        desc.append("，我们为您推荐以下").append(hairstyles.size()).append("款适合的发型：\n\n");
        
        for (int i = 0; i < hairstyles.size(); i++) {
            Map<String, Object> style = hairstyles.get(i);
            desc.append("【").append(style.get("name")).append("】\n");
            desc.append(style.get("description")).append("\n\n");
        }
        
        desc.append("💡 建议预约我们的专业发型师，为您提供更详细的造型建议。");
        return desc.toString();
    }
}

