package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.LoginAndLogonMapper;
import com.haircutsystem.Mapper.ServeMapper;
import com.haircutsystem.Mapper.UserMapper;
import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Services.UserService;
import com.haircutsystem.Pojo.Serve;
import com.haircutsystem.Pojo.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @date 2025-05-23 13:27
 * @description TODO: 用户类业务层
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    //注入用户数据层
    @Autowired
    UserMapper userMapper;

    @Lazy
    @Autowired
    ServeMapper serveMapper;

    @Autowired
    LoginAndLogonMapper loginAndLogonMapper;

    //将员工修改为普通用户
    @Override
    public Integer changeEmpToUser(Integer workId) {
        return userMapper.changeEmpToUser(workId);
    }

    //普通用户修改个人信息
    @Override
    public Integer updateUserInfo(User user) {
        // 如果要修改用户名，先检查新用户名是否已被其他用户使用
        if (user.getUserName() != null && !user.getUserName().trim().isEmpty() && user.getUserId() != null) {
            Integer count = loginAndLogonMapper.checkUserNameExistsExcludeUserId(user.getUserName().trim(), user.getUserId());
            if (count != null && count > 0) {
                throw new IllegalArgumentException("用户名已存在，请使用其他用户名");
            }
        }
        return userMapper.updateUserInfo(user);
    }

    //员工用户修改个人信息
    @Override
    public Integer updateEmpInfo(User user) {
        // 如果要修改用户名，先检查新用户名是否已被其他用户使用
        if (user.getUserName() != null && !user.getUserName().trim().isEmpty() && user.getUserId() != null) {
            Integer count = loginAndLogonMapper.checkUserNameExistsExcludeUserId(user.getUserName().trim(), user.getUserId());
            if (count != null && count > 0) {
                throw new IllegalArgumentException("用户名已存在，请使用其他用户名");
            }
        }
        Integer flag1 = userMapper.updateUserInfo(user);
        Integer flag2 = userMapper.updateEmpInfo(user);
        return flag1 + flag2;
    }

    //用户预约订单
    @Override
    @Transactional
    public List<Orders> userAddOrd(Orders orders) {
        Integer flag1 = userMapper.userAddOrd(orders);
        Integer flag2 = userMapper.userAddOrdServe(orders);
        //查询服务需要的时间
        Serve serve = serveMapper.getServe(orders.getStoreId(), orders.getServeId()).get(0);
        Integer time = serve.getServeTime();
        float orderTime = 0;
        if(time % 60 <= 30 && time % 60 > 0) {
            orderTime = (float) (time / 60 + 0.5);
        }else if (time % 60 ==0) {
            orderTime = (float) (time / 60);
        }else {
            orderTime = (float) (time / 60 + 1);
        }
        // 自动计算结束时间（新增的核心逻辑）
        orders.calculateEndTime(orderTime);
        //更新订单结束时间
        Integer flag3 = userMapper.updateOrdEndTime(orders);
        if (flag1+flag2+flag3 != 3){
            log.info("插入失败");
            return null;
        }
        List<Orders> order = userMapper.userGetOrd(orders.getUserId(), orders.getOrderId(), 1);
        return order;
    }

    //用户查询订单
    @Override
    public List<Orders> getOrdByUser(Integer userId, Integer orderId, Integer isPreorder) {
        return userMapper.userGetOrd(userId, orderId, isPreorder);
    }

    //用户删除订单
    @Override
    public Integer deleteOrdByUser(Integer userId, Integer orderId) {
        return userMapper.deleteOrdByUser(userId, orderId);
    }

    //用户修改预约订单
    @Override
    @Transactional
    public List<Orders> updateOrdByUser(Orders orders) {
        Integer flag2 = userMapper.userUpdateOrdServe(orders);
        //查询服务需要的时间
        Serve serve = serveMapper.getServe(orders.getStoreId(), orders.getServeId()).get(0);
        Integer time = serve.getServeTime();
        float orderTime;
        if(time % 60 <= 30 && time % 60 > 0) {
            orderTime = (float) (time / 60 + 0.5);
        }else if (time % 60 ==0) {
            orderTime = (float) (time / 60);
        }else {
            orderTime = (float) (time / 60 + 1);
        }
        // 自动计算结束时间（新增的核心逻辑）
        orders.calculateEndTime(orderTime);
        Integer flag1 = userMapper.userUpdateOrd(orders);
        //更新订单结束时间
        Integer flag3 = userMapper.updateOrdEndTime(orders);
        if (flag1+flag2+flag3 == 0){
            log.info("两张表均未进行修改");
            return null;
        }
        List<Orders> order = userMapper.userGetOrd(orders.getUserId(), orders.getOrderId(), null);
        if (order.isEmpty()){
            log.error("服务器繁忙");
            return null;
        }
        return order;
    }

    //获取用户信息
    @Override
    public User getUserInfo(Integer userId) {
        User user = userMapper.getUserInfo(userId);
        return user;
    }
}
     