package com.haircutsystem.Controller;

import com.haircutsystem.Services.StorePicturesService;
import com.haircutsystem.Pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @date 2025-06-06 10:53
 * @description TODO: 店铺类头像控制层
 */
@RestController
@Slf4j
public class StorePicturesController {

    @Autowired
    private StorePicturesService storePicturesService;

    /**
     * 上传店铺头像
     * @param storeId 店铺ID
     * @param file 头像文件
     * @return 包含头像URL的结果
     */
    @PostMapping("/store/avatar/upload")
    public Result uploadStoreAvatar(
            @RequestParam Integer storeId,
            @RequestParam MultipartFile file) {
        log.info("店铺ID: {} 上传头像", storeId);
        try {
            // 更新数据库
            String url = storePicturesService.addStoreAvatar(storeId, file);
            return Result.success(url);
        } catch (Exception e) {
            log.error("店铺头像上传失败", e);
            return Result.error("店铺头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取店铺头像URL
     * @param storeId 店铺ID
     * @return 包含头像URL的结果
     */
    @GetMapping("/store/avatar/get/{storeId}")
    public Result getStoreAvatar(@PathVariable Integer storeId) {
        log.info("获取店铺头像，店铺ID: {}", storeId);
        try {
            String url = storePicturesService.getStoreAvatar(storeId);
            return Result.success(url);
        } catch (Exception e) {
            log.error("获取店铺头像失败", e);
            return Result.error("获取店铺头像失败: " + e.getMessage());
        }
    }

    //新增店铺展示图片
    @PostMapping("/store/pictures/upload")
    public Result uploadStorePictures(@RequestParam Integer storeId, List<MultipartFile> pictures) {
        log.info("上传 {} 店铺图片", storeId);
        try {
            List<String> urls = storePicturesService.uploadStorePictures(storeId, pictures);
            return Result.success(urls);
        }catch (Exception e) {
            log.error("上传店铺头像失败");
            return Result.error(e.getMessage());
        }
    }

    //删除店铺图片
    @DeleteMapping("/store/pictures/delete")
    public Result deleteStorePictures(@RequestParam("storeId") Integer storeId, @RequestParam(value = "urls", required = false) List<String> urls) {
        try{
            log.info("删除 {} 店铺图片", storeId);
            storePicturesService.deleteStorePictures(storeId, urls);
            return Result.success();
        }catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    //查询店铺展示图片
    @GetMapping("/store/pictures/get/{storeId}")
    public Result getStorePictures(@PathVariable Integer storeId) {
        try{
            log.info("查询 {} 店铺的展示图片", storeId);
            List<String> urls = storePicturesService.getAllStorePictures(storeId);
            return Result.success(urls);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    //修改店铺展示图片
    @PutMapping("/store/pictures/update")
    public Result updateStorePictures(@RequestParam Integer storeId,
                                      @RequestParam List<String> oldUrls,
                                      @RequestParam List<MultipartFile> pictures) {
        log.info("修改店铺 {} 展示图片", storeId);
        try{
            List<String> newUrls = storePicturesService.updateStorePictures(storeId, oldUrls, pictures);
            return Result.success(newUrls);
        }catch (Exception e) {
            return Result.error(e.getMessage());
        }

    }

}
     