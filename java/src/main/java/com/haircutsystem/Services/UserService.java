package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Orders;
import com.haircutsystem.Pojo.User;

import java.util.List;

public interface UserService {
    Integer changeEmpToUser(Integer workId);

    Integer updateUserInfo(User user);

    Integer updateEmpInfo(User user);

    List<Orders> userAddOrd(Orders orders);

    List<Orders> getOrdByUser(Integer userId, Integer orderId, Integer isPreorder);

    Integer deleteOrdByUser(Integer userId, Integer orderId);

    List<Orders> updateOrdByUser(Orders orders);

    User getUserInfo(Integer userId);
}
