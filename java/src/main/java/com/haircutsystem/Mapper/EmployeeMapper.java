package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.Employee;
import org.apache.ibatis.annotations.Mapper;

import java.util.Date;
import java.util.List;

@Mapper
public interface EmployeeMapper {
    List<Employee> getEmpByUser(Integer storeId, Date date, Integer serveId);
}
