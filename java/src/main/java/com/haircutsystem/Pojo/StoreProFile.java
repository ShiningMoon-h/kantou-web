package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @date 2025-06-06 1:44
 * @description TODO: 店铺头像实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoreProFile {

    private final static Integer type=3;
    private Integer storeId;
    private String profilePicture;

    private List<String> preProfilePictures;

}
     