package com.haircutsystem.Pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @data
 * @description TODO: 评论类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cmt {
    private Integer comId;
    private Integer storeId;
    private Integer workId;
    private Integer userId;
    private Integer serveId;    //ID组
    private String comInfo;     //评论内容

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date comTime;  //评论时间

    private Integer comLevel;   //评价等级

    //封装其他数据
    private String userName;
    private String storeName;
    private String workName;
    private String serveName;
    private Integer orderId;
}
