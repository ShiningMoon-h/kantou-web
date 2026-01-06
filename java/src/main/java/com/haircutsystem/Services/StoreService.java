package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Employee;
import com.haircutsystem.Pojo.Store;
import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.WorkServe;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface StoreService {

    @Transactional
    Integer addStore(Store store, User user);

    Store getStoreByStoreId(Integer storeId);

    Integer deleteStore(Integer storeId);

    Integer updateStore(Store store);

    void addEmp(User user, Integer storeId);

    List<Employee> getEmp(Integer storeId, Integer workId);

    Employee deleteEmp(Integer workId, Integer storeId);

    Integer addServeToEmployee(WorkServe workServe);

    Integer deleteServeToEmployee(WorkServe workServe);

    Integer deleteComByStore(Integer storeId, Integer comId);

    List<Store> getAllStore();
}
