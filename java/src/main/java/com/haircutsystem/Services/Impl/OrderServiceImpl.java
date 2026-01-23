package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.OrderMapper;
import com.haircutsystem.Mapper.ServeMapper;
import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Services.OrderService;
import com.haircutsystem.Pojo.Serve;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @date 2025-05-24 21:29
 * @description TODO: 订单类业务层
 */
@Service
public class OrderServiceImpl implements OrderService {

    //注入订单类数据层
    @Autowired
    OrderMapper orderMapper;

    @Lazy
    @Autowired
    ServeMapper serveMapper;

    //店主查询订单
    @Override
    public List<Orders> getOrdByBoss(Integer storeId, Integer isPreorder) {
        return orderMapper.getOrdByBoss(storeId, isPreorder);
    }

    //店主删除订单
    @Override
    public Integer deleteOrdByBoss(Integer storeId, Integer orderId) {
        return orderMapper.deleteOrdByBoss(storeId, orderId);
    }

    //店主修改订单
    @Override
    @Transactional
    public Integer updateOrdByBoss(Orders orders) {
        Integer flag2 = orderMapper.updateOrderServe(orders);
        //查询服务需要的时间
        Serve serve = serveMapper.getServe(orders.getStoreId(), orders.getServeId()).get(0);
        if(serve == null){
            throw new RuntimeException();
        }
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
        Integer flag1 = orderMapper.updateOrder(orders);
        return flag1+flag2;
    }

    //店员查看订单
    @Override
    public List<Orders> getOrdByEmp(Integer workId, Integer isPreorder) {
        return orderMapper.getOrdByEmp(workId, isPreorder);
    }

    //店员删除订单
    @Override
    public Integer deleteOrdByEmp(Integer workId, Integer orderId) {
        return orderMapper.deleteOrdByEmp(workId, orderId);
    }

    //员工更新订单
    @Override
    public Integer updateOrdByEmp(Orders orders) {
        Integer flag2 = orderMapper.updateOrderServe(orders);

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

        Integer flag1 = orderMapper.updateOrder(orders);
        return flag1+flag2;
    }

    //根据服务号修改订单时间
    @Override
    public void updateOrder(Integer serveId, Integer serveTime) {
        float orderTime;
        if(serveTime % 60 <= 30 && serveTime % 60 > 0) {
            orderTime = (float) (serveTime / 60 + 0.5);
        }else if (serveTime % 60 ==0) {
            orderTime = (float) (serveTime / 60);
        }else {
            orderTime = (float) (serveTime / 60 + 1);
        }
        //查询该服务的预约订单
        List<Integer> orderIds = orderMapper.getPreOrdIdByServeId(serveId);
        if(orderIds.size() == 0){
            return;
        }
        for(Integer orderId : orderIds){
            //根据订单号获取订单
            Orders order = orderMapper.getPreOrdByOrderId(orderId);
            order.calculateEndTime(orderTime);
            //更新订单
            orderMapper.updateOrdEndTime(order);
        }
    }
}
     