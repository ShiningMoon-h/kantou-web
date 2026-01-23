package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Employee;

import java.util.Date;
import java.util.List;

public interface EmployeeService {
    List<Employee> getEmpByUser(Integer storeId, Date date, Integer serveId);
}
