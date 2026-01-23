package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @date 2025-06-06 1:46
 * @description TODO: 评论图片实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CmtPicture {

    private final static Integer type=4;
    private Integer comId;
    private List<String> pictures;

}
     