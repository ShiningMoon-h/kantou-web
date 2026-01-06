package com.haircutsystem.Controller;

import com.haircutsystem.Services.UserAvatarService;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Utils.AliyunOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;

/**
 * @date 2025-06-06 1:54
 * @description TODO: 用户头像控制层
 */
@Slf4j
@RestController
public class UserAvatarController {

    //注入用户头像类业务层
    @Autowired
    private UserAvatarService userAvatarService;

    @Value("${oss.bucket-name}")
    private String bucketName;

    @Value("${oss.endpoint}")
    private String endpoint;

    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param file 头像文件
     * @return 包含头像URL的结果
     */
    @PostMapping("/user/avatar/upload")
    public Result uploadAvatar(
            @RequestParam Integer userId,
            @RequestParam MultipartFile file) {

        log.info("用户ID: {} 上传头像", userId);

        try {
            // 上传到OSS并更新用户头像URL
            String avatarUrl = AliyunOSSUtils.upload(
                    endpoint,
                    bucketName,
                    file.getBytes(),
                    file.getOriginalFilename()
            );

            // 更新用户表
            userAvatarService.insertUserAvatar(userId, avatarUrl);

            return Result.success(avatarUrl);
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 根据用户ID获取当前头像URL
     * @param userId 用户ID
     * @return 包含头像URL的结果
     */
    @GetMapping("/user/avatar/get/{userId}")
    public Result getAvatarUrl(@PathVariable Integer userId) {
        log.info("获取用户头像URL请求，用户ID: {}", userId);
        try {
            String url = userAvatarService.getAvatarByUserId(userId);
            if (url == null || url.isEmpty()) {
                log.info("用户未上传过头像，返回默认头像");
                url = "https://cqupt-databasecompetetion.oss-cn-chengdu.aliyuncs.com/AvatarDefault.png";
                return Result.success(url);
            }
            return Result.success(url);
        } catch (Exception e) {
            log.error("获取用户头像URL失败");
            return Result.error("获取用户头像URL失败: " + e.getMessage());
        }
    }

    //获取该用户所有使用过的头像
    @GetMapping("/user/avatar/getAll/{userId}")
    public Result getAllAvatarUrl(@PathVariable Integer userId) {
        log.info("查询 {} 的全部头像", userId);
        try{
            List<HashMap<Integer, String>> urls = userAvatarService.getAllAvatarByUserId(userId);
            if(urls.isEmpty()){
                return Result.success();
            }
            return Result.success(urls);
        } catch (Exception e) {
            log.error("获取用户历史头像失败");
            return Result.error("获取用户历史头像失败:" + e.getMessage());
        }
    }

}
     