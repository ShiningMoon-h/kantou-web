package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @date 2025-05-09 14:33
 * @description TODO: 登录/注册类——含token信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCheckInfo {
    private Integer userId;
    private String userName;
    private Integer type;
    private String token;

    //老板登录返回拥有的店铺Id
    private Integer storeId;
}
     