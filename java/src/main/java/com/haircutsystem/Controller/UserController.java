package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.OrderService;
import com.haircutsystem.Services.UserService;
import com.haircutsystem.Pojo.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @date 2025-05-25 14:52
 * @description TODO: 用户类控制层
 */
@RestController
@Slf4j
public class UserController {

    //注入用户类业务层
    @Autowired
    UserService userService;
    //注入订单类业务层
    @Autowired
    private OrderService orderService;

    //普通用户修改个人信息
    @PutMapping("/user/updateInfo")
    public Result updateUserInfo(@RequestBody User user) {
        log.info("用户修改个人信息请求");
        try {
            Integer flag = userService.updateUserInfo(user);
            if (flag == 0){
                return Result.success("修改失败或未进行修改");
            }
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("修改用户信息失败", e);
            return Result.error("修改失败，请重试");
        }
    }

    //员工用户修改个人信息
    @PutMapping("/user/Emp")
    public Result updateEmpInfo(@RequestBody User user) {
        log.info("员工用户修改个人信息请求");
        try {
            Integer flag = userService.updateEmpInfo(user);
            if (flag == 0){
                return Result.success("修改失败或未进行修改");
            }
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("修改员工信息失败", e);
            return Result.error("修改失败，请重试");
        }
    }

    //用户预约订单
    @PostMapping("/user/addOrd")
    public Result addOrdByUser(@RequestBody Orders orders) {
        log.info("用户预约订单请求");
        List<Orders> order = userService.userAddOrd(orders);
        if (order.isEmpty()){
            log.info("执行失败");
            return Result.error("预约失败");
        }
        return Result.success(order.get(0));
    }

    //用户查看订单
    @GetMapping("/user/getOrd")
    public Result getOrdByUser(@RequestParam("userId") Integer userId, @RequestParam(value = "orderId", required = false) Integer orderId, @RequestParam(value = "isPreorder", required = false) Integer isPreorder) {
        log.info("用户查看订单请求");
        List<Orders> orders = userService.getOrdByUser(userId, orderId, isPreorder);
        if (orders.isEmpty()){
            return Result.success("查询失败或订单为空");
        }
        return Result.success(orders);
    }

    //用户删除订单
    @DeleteMapping("/user/deleteOrd/{userId}/{orderId}")
    public Result deleteOrdByUser(@PathVariable("userId") Integer userId, @PathVariable("orderId") Integer orderId) {
        log.info("用户删除订单请求");
        Integer flag = userService.deleteOrdByUser(userId, orderId);
        if (flag == 0){
            log.info("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success();
    }

    //用户修改预约订单
    @PutMapping("/user/updateOrd")
    public Result updateOrdByUser(@RequestBody Orders orders) {
        log.info("用户修改订单请求");
        List<Orders> order = userService.updateOrdByUser(orders);
        if (order.isEmpty()){
            return Result.error("修改失败");
        }
        return Result.success(order.get(0));
    }

    //用户获取个人信息
    @GetMapping("/user/getInfo/{userId}")
    public Result getInfoByUserId(@PathVariable("userId") Integer userId) {
        log.info("用户 {} 获取个人信息", userId);
        User user = userService.getUserInfo(userId);
        if (user == null){
            return Result.error("服务器错误");
        }
        return Result.success(user);
    }


}
     