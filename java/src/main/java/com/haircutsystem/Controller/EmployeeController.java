package com.haircutsystem.Controller;

import com.haircutsystem.Services.EmployeeService;
import com.haircutsystem.Pojo.Employee;
import com.haircutsystem.Pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @date 2025-05-24 17:16
 * @description TODO: 员工类控制层
 */
@RestController
@Slf4j
public class EmployeeController {

    @Autowired
    EmployeeService employeeService;

    //根据店铺和服务选择员工
    @GetMapping("/emp/get")
    public Result getEmployee(@RequestParam("storeId") Integer storeId,
                              @RequestParam(value = "serveId", required = false) Integer serveId,
                              @RequestParam(value = "date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        log.info("根据店铺和服务查询员工");
        List<Employee> emps = employeeService.getEmpByUser(storeId, date, serveId);
        if (emps.isEmpty()) {
            return Result.error("服务器内部异常");
        }
        return Result.success(emps);
    }

}
     