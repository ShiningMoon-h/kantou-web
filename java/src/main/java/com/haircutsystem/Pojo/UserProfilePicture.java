package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @date 2025-06-06 1:38
 * @description TODO: 用户头像实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfilePicture {

    private final static Integer type=1;
    private Integer userId;
    private String profilePicture;

    private List<String> preProfilePictures;

}
     