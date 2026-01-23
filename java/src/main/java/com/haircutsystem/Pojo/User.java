package com.haircutsystem.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @data
 * @description TODO: 用户类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    private Integer userId;
    private String userName;
    private String userPwd;
    private char userGender;
    private String userPhone;
    private Integer type;   //用户类型 0(老板) 1(职员) 2(会员)
    //类似有三个checkbox三选一

    //封装其他数据
    private String workName;
    private List<StoreUser> storeUsers;
}


