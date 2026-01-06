package com.haircutsystem.Controller;

import com.haircutsystem.Services.EmpAvatarService;
import com.haircutsystem.Pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @date 2025-06-06 17:17
 * @description TODO: 员工工作头像控制层
 */
@RestController
@Slf4j
public class EmpAvatarController {

    @Autowired
    private EmpAvatarService empAvatarService;



    //员工上传头像
    @PostMapping("/emp/avatar/upload")
    public Result uploadEmpAvatar(@RequestParam("workId")Integer workId, @RequestParam MultipartFile file){
        log.info("店铺ID: {} 上传头像", workId);
        try {
            // 更新到oss和数据库
            String url = empAvatarService.updateEmpAvatar(workId, file);
            return Result.success(url);
        } catch (Exception e) {
            log.error("店铺头像上传失败", e);
            return Result.error("店铺头像上传失败: " + e.getMessage());
        }
    }

    //查询员工头像
    @GetMapping("/emp/avatar/get/{workId}")
    public Result getEmpAvatar(@PathVariable Integer workId) {
        log.info("查询 {} 的头像", workId);
        String url = empAvatarService.getEmpAvatar(workId);
        if(url == null || url.isBlank()){
            url = "https://cqupt-databasecompetetion.oss-cn-chengdu.aliyuncs.com/AvatarDefault.png";
            return Result.success(url);
        }
        return Result.success(url);
    }

}
     