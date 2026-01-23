package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @data
 * @description TODO: 职工类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
    private Integer workId;
    private Integer storeId;
    private String workName;//职工姓名
    private char workGender;//职工性别
    private Integer workStatus;//职工状态（0/1）（暂留）

    private List<BusyTime> busyTimeList;
}