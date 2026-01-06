package com.haircutsystem.Pojo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @data
 * @description TODO: 店铺-会员类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoreUser {
    private Integer userId;
    private Integer storeId;
    private float userCount;
    private Integer userStatus;

    //封装其他数据
    private String storeName;
}
