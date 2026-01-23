package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Pojo.Serve;
import com.haircutsystem.Services.ServeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * @date 2025-05-24 15:10
 * @description TODO: 服务类控制层
 */
@RestController
@Slf4j
public class ServeController {

    //注入服务类业务层
    @Autowired
    private ServeService serveService;

    //店主新增店铺服务
    @PostMapping("/store/addServe")
    public Result addServe(@RequestBody Serve serve) {
        log.info("店铺新增服务请求");
        Integer flag = serveService.addServe(serve);
        if(flag == 0){
            log.info("插入语句失败");
            return Result.error("新增失败");
        }
        return Result.success(serve);
    }

    //查询店铺服务
    @GetMapping({"/store/getServe/{storeId}/{serveId}", "/store/getServe/{storeId}"})
    public Result getServe(@PathVariable("storeId") Integer storeId, @PathVariable(value = "serveId", required = false) Integer serveId) {
        log.info("查询店铺服务请求");
        List<Serve> serves = serveService.getServe(storeId, serveId);
        if(serves == null){
            log.info("查询失败");
            return Result.error("查询结果为空");
        }
        return Result.success(serves);
    }

    //店主删除店铺服务项目
    @DeleteMapping("/store/deleteServe")
    public Result deleteServe(@RequestBody HashMap<String, Object> requestBody) {
        log.info("删除服务项目请求");
        //解析字典数据
        Integer storeId = (Integer) requestBody.get("storeId");
        Integer serveId = (Integer) requestBody.get("serveId");

        List<Serve> serve = serveService.getServe(storeId, serveId);
        if(serve == null){
            log.info("查询数据为空");
            return Result.error("数据库出错");
        }
        Integer flag = serveService.deleteServe(storeId, serveId);
        if(flag == 0){
            log.info("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success(serve);
    }

    //店主修改店铺服务项目
    @PutMapping("/store/updateServe")
    public Result updateServe(@RequestBody Serve serve) {
        log.info("修改服务请求");
        List<Serve> serve1 = serveService.updateServe(serve);
        if(serve1.isEmpty()){
            log.info("系统错误");
            return Result.error("修改失败");
        }
        return Result.success(serve1.get(0));
    }

    //店主根据id查员工已被授权的服务
    @GetMapping("/serve/getEmpServes/{workId}")
    public Result getEmpServes(@PathVariable("workId") Integer workId) {
        log.info("查询员工 {} 的服务项目", workId);
        List<Serve> serves = serveService.getEmpServes(workId);
        return Result.success(serves);
    }

}
     