package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.Orders;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper {

    //查询订单表
    List<Orders> getOrdByBoss(Integer storeId, Integer isPreorder);

    //删除订单表
    @Delete("delete from orders where store_id=#{storeId} and order_id=#{orderId}")
    Integer deleteOrdByBoss(Integer storeId, Integer orderId);

    //修改订单表
    @Update("update orders set order_price=#{orderPrice}, begin_time=#{beginTime}, end_time=#{endTime}, is_preorder=#{isPreorder} where order_id=#{orderId}")
    Integer updateOrder(Orders orders);

    //修改订单-服务表
    @Update("update order_serve set serve_id=#{serveId}, work_id=#{workId} where order_id=#{orderId}")
    Integer updateOrderServe(Orders orders);

    //查询订单表
    List<Orders> getOrdByEmp(Integer workId, Integer isPreorder);

    //删除订单表
    @Delete("delete from orders where order_id=#{orderId} and (select work_id from order_serve where order_id=#{orderId})=#{workId}")
    Integer deleteOrdByEmp(Integer workId, Integer orderId);

    //根据服务号查询对应预约订单
    List<Integer> getPreOrdIdByServeId(Integer serveId);

    //根据订单号查询订单表
    @Select("select order_id, end_time from orders where order_id=#{orderId}")
    Orders getPreOrdByOrderId(Integer orderId);

    //更新订单结束时间
    @Update("update orders set end_time = #{endTime} where order_id=#{orderId}")
    void updateOrdEndTime(Orders order);
}
     