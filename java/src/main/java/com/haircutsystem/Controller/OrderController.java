package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * @date 2025-05-24 21:21
 * @description TODO: 订单类控制层
 */
@RestController
@Slf4j
public class OrderController {

    //注入订单类业务层
    @Autowired
    OrderService orderService;

    //店主查询店铺订单
    @GetMapping({"/store/getOrd/{storeId}/{isPreorder}", "/store/getOrd/{storeId}"})
    public Result getOrdByBoss(@PathVariable("storeId") Integer storeId, @PathVariable(required = false, value = "isPreorder") Integer isPreorder) {
        log.info("店主查看订单请求");

        List<Orders> orders;
        if(isPreorder != null&&(isPreorder == 0 || isPreorder == 1)) {
            log.info("查询指定订单");
            orders = orderService.getOrdByBoss(storeId, isPreorder);
        }else {
            log.info("查询该店所有订单");
            orders = orderService.getOrdByBoss(storeId, 3);
        }
        if(orders.isEmpty()){
            return Result.success("查询失败或订单为空");
        }
        return Result.success(orders);
    }

    //店主删除订单
    @DeleteMapping("/store/deleteOrd")
    public Result deleteOrdByBoss(@RequestBody HashMap<String, Object> requestBody) {
        log.info("店主删除订单请求");

        //解析字典数据
        Integer storeId = (Integer) requestBody.get("storeId");
        Integer orderId = (Integer) requestBody.get("orderId");

        Integer flag = orderService.deleteOrdByBoss(storeId, orderId);
        if(flag == 0){
            log.info("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success();
    }

    //店主修改订单
    @PutMapping("/store/updateOrd")
    public Result updateOrdByBoss(@RequestBody Orders orderRequest) {
        log.info("店主修改订单请求: {}", orderRequest);

        Integer flag = 0;
        // 直接使用接收到的对象
        flag = orderService.updateOrdByBoss(orderRequest);

        if(flag == 0){
            log.info("修改语句执行失败");
            return Result.error("修改失败");
        }
        return Result.success();
    }

    //员工查看自己的订单
    @GetMapping({"/store/Emp/{workId}/{isPreorder}", "/store/Emp/{workId}"})
    public Result getOrdByEmp(@PathVariable("workId") Integer workId, @PathVariable(value = "isPreorder", required = false)Integer isPreorder) {
        log.info("店员查看订单");
        List<Orders> orders;
        if (isPreorder != null&&(isPreorder == 0 || isPreorder == 1)) {
            log.info("查看指定订单");
            orders = orderService.getOrdByEmp(workId, isPreorder);
        }else{
            log.info("查看全部订单");
            orders = orderService.getOrdByEmp(workId, 3);
        }
        if(orders.isEmpty()){
            return Result.success("查询失败或订单为空");
        }
        return Result.success(orders);
    }

    //店员删除订单
    @DeleteMapping("/store/Emp/{workId}/{orderId}")
    public Result deleteOrdByEmp(@PathVariable("workId") Integer workId, @PathVariable("orderId") Integer orderId) {
        log.info("员工删除订单请求");

        List<Orders> order = orderService.getOrdByEmp(workId, orderId);
        if(order.isEmpty()){
            return Result.error("数据库中无该订单信息");
        }
        Integer flag = orderService.deleteOrdByEmp(workId, orderId);
        if(flag == 0){
            log.info("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success();
    }

    //店员修改订单
    @PutMapping("/store/Emp/updateOrd")
    public Result updateOrdByEmp(@RequestBody Orders orderRequest) {
        log.info("员工修改订单请求: {}", orderRequest);

        // 直接使用接收到的对象
        Integer flag = orderService.updateOrdByEmp(orderRequest);

        if(flag != 2){
            log.info("修改语句执行失败");
            return Result.error("修改失败");
        }
        return Result.success();
    }



}
     