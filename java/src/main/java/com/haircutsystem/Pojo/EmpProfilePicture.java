package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @date 2025-06-06 1:41
 * @description TODO: 员工工作头像实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmpProfilePicture {

    private final static Integer type=2;
    private Integer workId;
    private String profilePicture;

    private List<String> preProfilePictures;

}
     