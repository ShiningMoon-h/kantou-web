package com.haircutsystem.Controller;

import com.haircutsystem.Services.CmtPictureService;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Utils.AliyunOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @date 2025-06-07 20:05
 * @description TODO: 评论图片控制层
 */
@RestController
@Slf4j
public class CmtPictureController {

    @Autowired
    private CmtPictureService cmtPictureService;

    //新增评论时插入图片
    @PostMapping("/cmt/pictures/upload")
    public Result uploadCmtPicture(@RequestParam Integer comId, @RequestParam List<MultipartFile> pictures){
        log.info("上传评论 {} 图片请求", comId);
        try{
            List<String> urls = cmtPictureService.uploadCmtPictures(comId, pictures);
            return Result.success(urls);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    //删除评论时删除图片
    @DeleteMapping("/cmt/pictures/delete/{comId}")
    public Result deleteAllCmtPicture(@PathVariable("comId") Integer comId){
        log.info("删除评论的图片");
        try{
            cmtPictureService.deleteCmtPictures(comId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    //查询评论图片
    @GetMapping("/cmt/pictures/get/{comId}")
    public Result getCmtPictures(@PathVariable("comId") Integer comId){
        log.info("查询 {} 评论的图片", comId);
        List<String> urls = cmtPictureService.getPicturesByComId(comId);
        return Result.success(urls);
    }

    //修改评论时更新图片
    @PutMapping("/cmt/pictures/update")
    public Result updateCmtPictures(@RequestParam("comId") Integer comId,
                                    @RequestParam(value = "picture", required = false) List<MultipartFile> pictures,
                                    @RequestParam("oldUrls") List<String> oldUrls) {
        log.info("修改 {} 的评论图片", comId);
        try {
            cmtPictureService.updateCmtPictures(comId, pictures, oldUrls);
            //返回修改后的图片url
            List<String> newUrls = cmtPictureService.getPicturesByComId(comId);
            return Result.success(newUrls);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

}
     