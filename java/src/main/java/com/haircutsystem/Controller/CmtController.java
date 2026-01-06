package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.Cmt;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.CmtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @date 2025-05-25 19:44
 * @description TODO: 评论类控制层-
 */
@RestController
@Slf4j
public class CmtController {

    //注入评论类业务层
    @Autowired
    CmtService cmtService;

    //用户发表评论
    @PostMapping("/comment/add")
    public Result addComment(@RequestBody Cmt cmt){
        log.info("发表评论请求");
        try {
            Integer comId = cmtService.addComment(cmt);
            return Result.success(comId);
        }catch (Exception e){
            return Result.error(e.getMessage());
        }

    }

    //用户删除评论
    @DeleteMapping("/comment/delete/{userId}/{comId}")
    public Result deleteComment(@PathVariable Integer userId, @PathVariable Integer comId){
        log.info("用户删除评论请求");
        Integer flag = cmtService.deleteComment(userId, comId);
        if(flag == 0){
            log.error("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success();
    }

    //用户查看自己的评论
    @GetMapping("/comment/get/{storeId}")
    public Result getComment(@RequestParam(value = "userId", required = false) Integer userId,
                             @PathVariable(value = "storeId", required = false) Integer storeId,
                             @RequestParam(value = "workId", required = false) Integer workId,
                             @RequestParam(value = "serveId", required = false) Integer serveId){
        log.info("用户查看自己评论请求");
        List<Cmt> cmts = cmtService.getComment(userId, storeId, workId, serveId);
        if(cmts.size() == 0){
            return Result.success("查询结果为空");
        }
        return Result.success(cmts);
    }

    //用户修改自己的评论
    @PutMapping("/comment/update")
    public Result updateComment(@RequestBody Cmt cmt){
        log.info("用户修改评论请求");
        Integer flag = cmtService.updateComment(cmt);
        if(flag == 0){
            log.error("更新语句执行失败");
            return Result.error("修改失败");
        }
        return Result.success();
    }

    //用户查看店铺评论
    @GetMapping("/comment/getAll/{storeId}")
    public Result getAllComment(@PathVariable Integer storeId){
        log.info("用户查看店铺所有评论请求");
        List<Cmt> cmts = cmtService.getAllComment(storeId);
        if(cmts.size() == 0){
            log.info("查询结果为空");
            return Result.error("查询失败或店铺评论为空");
        }
        return Result.success(cmts);
    }



}
     