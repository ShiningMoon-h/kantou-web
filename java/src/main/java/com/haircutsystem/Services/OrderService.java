package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Orders;

import java.util.List;

public interface OrderService {
    List<Orders> getOrdByBoss(Integer storeId, Integer isPreorder);

    Integer deleteOrdByBoss(Integer storeId, Integer orderId);

    Integer updateOrdByBoss(Orders orders);

    List<Orders> getOrdByEmp(Integer workId, Integer isPreorder);

    Integer deleteOrdByEmp(Integer workId, Integer orderId);

    Integer updateOrdByEmp(Orders orders);

    void updateOrder(Integer serveId, Integer serveTime);
}
