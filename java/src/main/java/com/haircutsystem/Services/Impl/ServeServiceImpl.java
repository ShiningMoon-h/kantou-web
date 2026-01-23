package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.ServeMapper;
import com.haircutsystem.Services.OrderService;
import com.haircutsystem.Pojo.Serve;
import com.haircutsystem.Services.ServeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @date 2025-05-24 15:11
 * @description TODO: 服务类业务层
 */
@Service
public class ServeServiceImpl implements ServeService {

    //注入服务类数据层
    @Autowired
    private ServeMapper serveMapper;

    @Lazy
    @Autowired
    private OrderService orderService;


    //新增服务项目
    @Override
    public Integer addServe(Serve serve) {
        return serveMapper.addServe(serve);
    }

    //查询店铺服务项目
    @Override
    public List<Serve> getServe(Integer storeId, Integer serveId) {
        return serveMapper.getServe(storeId, serveId);
    }

    //店主删除服务项目
    @Override
    public Integer deleteServe(Integer storeId, Integer serveId) {
        return serveMapper.deleteServe(storeId, serveId);
    }

    //修改服务项目
    @Override
    @Transactional
    public List<Serve> updateServe(Serve serve) {
        Serve serve1 = getServe(serve.getStoreId(), serve.getServeId()).get(0);
        if(serveMapper.updateServe(serve) == 0){
            return null;
        }
        if(serve.getServeTime() != serve1.getServeTime()){
            orderService.updateOrder(serve.getServeId(), serve1.getServeTime());
        }
        return serveMapper.getServe(serve.getStoreId(), serve.getServeId());
    }

    @Override
    public List<Serve> getEmpServes(Integer workId) {
        return serveMapper.getEmpServes(workId);
    }
}
     