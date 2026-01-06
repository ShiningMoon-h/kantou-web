package com.haircutsystem.Services.Impl;

import com.haircutsystem.Pojo.Employee;
import com.haircutsystem.Mapper.StoreMapper;
import com.haircutsystem.Services.StoreService;
import com.haircutsystem.Pojo.Store;
import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.WorkServe;
import com.haircutsystem.Services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @date 2025-05-22 13:03
 * @description TODO: 店铺类业务层
 */
@Service
@Slf4j
public class StoreServiceImpl implements StoreService {

    //注入数据层
    @Autowired
    private StoreMapper storeMapper;

    @Autowired
    @Lazy
    private UserService userService;


    //店主新增店铺
    @Override
    public Integer addStore(Store store, User user) {
        Integer flag1 = storeMapper.addStore(store);
        User user1 = userService.getUserInfo(user.getUserId());
        Integer flag2 = storeMapper.addBoss(user1, store.getStoreId());
        return flag1+flag2;
    }

    //根据店铺号查询店铺
    @Override
    public Store getStoreByStoreId(Integer storeId) {
        Store store = storeMapper.getStoreByStoreId(storeId);
        return store;
    }

    //店主删除店铺
    @Override
    public Integer deleteStore(Integer storeId) {
        Integer flag = storeMapper.deleteStore(storeId);
        return flag;
    }

    //店主修改店铺信息
    @Override
    public Integer updateStore(Store store) {
        Integer flag = storeMapper.updateStore(store);
        return flag;
    }

    //店主新增员工
    @Override
    public void addEmp(User user, Integer storeId) {
        //判断用户表中是否有该员工
        User userInfo = userService.getUserInfo(user.getUserId());
        if (userInfo == null){
            log.error("此ID对应用户为空");
            throw new IllegalArgumentException("新增失败，无该ID用户");
        }
        //判断该用户是否已经是员工
        Employee emp = storeMapper.checkUserIsEmp(user.getUserId());
        if(emp != null){
            throw new IllegalArgumentException("插入失败，该用户已经是店铺员工");
        }
        Integer flag = 0;
        flag = storeMapper.addEmp(user, storeId);
        if(flag == 0){
            throw new IllegalArgumentException("服务器错误");
        }
    }

    //查询店铺员工
    @Override
    public List<Employee> getEmp(Integer storeId, Integer workId) {
        List<Employee> emp = storeMapper.getEmp(storeId, workId);
        return emp;
    }

    //根据员工工作号和店铺号删除员工
    @Override
    public Employee deleteEmp(Integer workId, Integer storeId) {
        List<Employee> emp = storeMapper.getEmp(storeId, workId);
        if(emp.isEmpty()){
            log.error("未查到 {} 店铺 {} 员工的信息", storeId, workId);
            throw new IllegalArgumentException("员工不存在");
        }
        log.info("要删除的员工为 {}", emp);
        Integer flag1 = storeMapper.deleteEmp(workId, storeId);
        Integer flag2 = userService.changeEmpToUser(workId);
        if(flag2 + flag1 != 2){
            log.error("有删除语句执行失败");
            throw new IllegalArgumentException("删除失败");
        }
        return emp.get(0);
    }

    //授权该员工服务
    @Override
    public Integer addServeToEmployee(WorkServe workServe) {
        return storeMapper.addServeToEmployee(workServe);
    }

    //取消授权该员工服务
    @Override
    public Integer deleteServeToEmployee(WorkServe workServe) {
        return storeMapper.deleteServeToEmployee(workServe);
    }

    @Override
    public Integer deleteComByStore(Integer storeId, Integer comId) {
        return storeMapper.deleteComByStore(storeId, comId);
    }

    //查询所有店铺
    @Override
    public List<Store> getAllStore() {
        List<Store> stores = storeMapper.getAllStore();
        return stores;
    }
}
     