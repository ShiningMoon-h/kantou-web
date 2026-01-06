package com.haircutsystem.Controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/image-analyze")
public class ImageAnalyzeController {

    private final String APIKey = "R_koZcmtZFQiq4kKFDucIUnuSpXgMsGC";
    private final String APISecret = "QXghmmxmGtEW1iTMEFqb0KSzoiaYqmJ_";
    private final String APIUrl = "https://api-cn.faceplusplus.com/facepp/v3/detect";

    // 接收前端上传的图片并调用Face++ API分析
    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyzeFace(@RequestParam("image") MultipartFile image) {
        try {
            // 构建请求参数
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("api_key", APIKey);
            body.add("api_secret", APISecret);
            body.add("image_file", image.getResource());

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // 创建请求实体
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // 创建 RestTemplate 用于发送请求
            RestTemplate restTemplate = new RestTemplate();

            // 发送POST请求到 Face++ API
            ResponseEntity<Map> response = restTemplate.exchange(APIUrl, HttpMethod.POST, requestEntity, Map.class);

            // 返回分析结果
            return new ResponseEntity<>(response.getBody(), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error analyzing image", e);
            return new ResponseEntity<>(Map.of("error", "Image analysis failed"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
