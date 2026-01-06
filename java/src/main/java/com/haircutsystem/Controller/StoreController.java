package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.*;
import com.haircutsystem.Services.StoreService;
import com.haircutsystem.Services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * @date 2025-05-22 12:58
 * @description TODO: 店铺类管理层
 */
@RestController
@Slf4j
public class StoreController {

    //注入店铺类业务层
    @Autowired
    StoreService storeService;

    //注入普通用户类业务层
    @Autowired
    UserService userService;

    //店主创建店铺
    @PostMapping("/store/add")
    public Result addStore(@RequestBody HashMap<String, Object> requestMap) {
        log.info("店主新增店铺");

        // 从 Map 中提取参数（需处理类型转换）
        String storeName = (String) requestMap.get("storeName");
        String storeAddress = (String) requestMap.get("storeAddress");
        Integer userId = Integer.valueOf(requestMap.get("userId").toString());

        Store store = new Store();
        store.setStoreName(storeName);
        store.setStoreAddress(storeAddress);
        User user = new User();
        user.setUserId(userId);
        Integer flag = storeService.addStore(store, user);
        if(flag != 2){
            log.info("插入语句执行失败");
            return Result.error("新增店铺失败");
        }
        return Result.success(store);
    }

    //店主删除店铺
    @DeleteMapping("/store/deleteStore/{storeId}")
    public Result deleteStore(@PathVariable Integer storeId) {
        log.info("删除店铺：{} 前查询", storeId);
        Store store = storeService.getStoreByStoreId(storeId);
        if (store == null) {
            return Result.error("店铺异常，请重试");
        }
        Integer flag = storeService.deleteStore(storeId);
        if(flag == 0){
            log.info("删除语句执行失败");
            return Result.error("店铺删除失败，请重试");
        }
        return Result.success(store);
    }

    //查看店铺信息
    @GetMapping("/store/getStore/{storeId}")
    public Result getStore(@PathVariable Integer storeId) {
        Store store = storeService.getStoreByStoreId(storeId);
        if (store == null) {
            log.info("查询店铺：{} 失败", storeId);
            return Result.error("店铺查询失败，请重试");
        }
        return Result.success(store);
    }

    //店主修改店铺信息
    @PutMapping("store/updateStore")
    public Result updateStore(@RequestBody Store store) {
        log.info("修改店铺：{}", store);
        Integer flag = storeService.updateStore(store);
        if(flag == 0){
            log.info("更新语句执行失败");
            return Result.error("店铺更新失败，请重试");
        }
        return Result.success(store);
    }

    //店主新增员工
    @PostMapping("/store/addEmp/{storeId}")
    public Result addEmp(@RequestBody User user, @PathVariable Integer storeId) {
        log.info("店主新增员工");
        try {
            storeService.addEmp(user, storeId);
            List<Employee> emp = storeService.getEmp(storeId, user.getUserId());
            return Result.success(emp);
        }catch (Exception e){
            return Result.error(e.getMessage());
        }
    }

    //店主删除员工
    @DeleteMapping("/store/deleteEmp/{workId}/{storeId}")
    public Result deleteEmp(@PathVariable("workId") Integer workId, @PathVariable("storeId") Integer storeId) {
        log.info("店主删除员工");
        try {
            Employee emp = storeService.deleteEmp(workId, storeId);
            return Result.success(emp);
        }catch (Exception e){
            return Result.error(e.getMessage());
        }
    }

    //店主查询店铺员工信息
    @GetMapping({"/store/getEmp/{storeId}/{workId}", "/store/getEmp/{storeId}"})
    public Result getEmp(@PathVariable("storeId") Integer storeId, @PathVariable(value = "workId", required = false) Integer workId) {
        log.info("店主查询员工");
        List<Employee> emps = storeService.getEmp(storeId, workId);
        if(emps.isEmpty()){
            return Result.error("查询失败");
        }
        return Result.success(emps);
    }

    //店主授权员工服务
    @PostMapping("/store/manageServe/add")
    public Result addServeToEmployee(@RequestBody WorkServe workServe) {
        log.info("店主授权服务请求");
        Integer flag = storeService.addServeToEmployee(workServe);

        if(flag == 0){
            log.info("插入语句执行失败");
            return Result.error("授权失败");
        }
        return Result.success();
    }

    //店主删除员工服务
    @DeleteMapping("/store/manageServe/delete")
    public Result deleteServeToEmployee(@RequestBody WorkServe workServe) {
        log.info("店主删除员工服务请求");

        Integer flag = storeService.deleteServeToEmployee(workServe);

        if(flag == 0){
            log.info("删除语句执行失败");
            return Result.error("取消授权失败");
        }
        return Result.success();
    }

    //店主删除本店评论
    @DeleteMapping("/store/deleteCom")
    public Result deleteCom(@RequestBody HashMap<String, Object> requestMap) {
        log.info("店主删除本店评论");
        //解析字典数据
        Integer storeId = (Integer) requestMap.get("storeId");
        Integer comId = (Integer) requestMap.get("comId");

        Integer flag = storeService.deleteComByStore(storeId, comId);

        if(flag == 0){
            log.info("删除语句异常");
            return Result.error("删除此评论失败");
        }
        return Result.success();
    }

    //查询所有店铺
    @GetMapping("/store/getAll")
    public Result getAllStore() {
        log.info("查询所有店铺信息请求");
        List<Store> stores = storeService.getAllStore();
        if(stores.isEmpty()){
            return Result.success("暂无店铺");
        }
        return Result.success(stores);
    }


}
     