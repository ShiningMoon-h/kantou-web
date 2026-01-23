package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Update("update user set type=2 where user_id=#{workId}")
    Integer changeEmpToUser(Integer workId);

    //修改用户表
    Integer updateUserInfo(User user);

    //修改员工表
    Integer updateEmpInfo(User user);

    //插入订单表
    @Insert("insert into orders(store_id, order_price, begin_time, user_id, is_preorder)"+
    "values(#{storeId}, #{orderPrice}, #{beginTime}, #{userId}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "orderId", keyColumn = "order_id")
    Integer userAddOrd(Orders orders);

    //插入订单-服务表
    Integer userAddOrdServe(Orders orders);

    //查询订单表
    List<Orders> userGetOrd(Integer userId, Integer orderId, Integer isPreorder);

    //删除订单表
    @Delete("delete from orders where user_id=#{userId} and order_id=#{orderId}")
    Integer deleteOrdByUser(Integer userId, Integer orderId);

    //修改订单表
    Integer userUpdateOrd(Orders orders);

    //修改订单-服务表
    Integer userUpdateOrdServe(Orders orders);

    //修改订单表（添加结束时间）
    @Update("update orders set end_time=#{endTime} where order_id=#{orderId}")
    Integer updateOrdEndTime(Orders orders);

    User getUserInfo(Integer userId);
}
