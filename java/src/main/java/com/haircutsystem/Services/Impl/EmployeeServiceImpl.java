package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.EmployeeMapper;
import com.haircutsystem.Services.EmployeeService;
import com.haircutsystem.Pojo.Employee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @date 2025-05-24 17:18
 * @description TODO: 员工类控制层
 */
@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    EmployeeMapper employeeMapper;

    //根据店铺和服务查找员工
    @Override
    public List<Employee> getEmpByUser(Integer storeId, Date date, Integer serveId) {
        List<Employee> emps = employeeMapper.getEmpByUser(storeId, date, serveId);
        return emps;
    }
}
     