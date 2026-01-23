package com.haircutsystem.Pojo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @data
 * @description TODO: 店铺类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Store {
    private Integer storeId;//店铺ID
    private String storeName;//店铺名
    private String storeAddress;//店铺地址
}
