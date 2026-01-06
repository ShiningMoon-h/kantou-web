package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.LoginAndLogonMapper;
import com.haircutsystem.Services.LoginAndLogonService;
import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.UserCheckInfo;
import com.haircutsystem.Utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;


/**
 * @date 2025-05-09 1:48
 * @description TODO: 登录/注册逻辑层实现
 */
@Service
@Slf4j
@Transactional
public class LoginAndLogonServiceImpl implements LoginAndLogonService {

    @Autowired
    private LoginAndLogonMapper loginAndLogonMapper;

    //登录认证
    @Override
    public UserCheckInfo login(User user) {
        UserCheckInfo userCheckInfo = loginAndLogonMapper.login(user);
        if(userCheckInfo!=null){
            //查询不为空生成jwt
            //自定义有效载荷——id、name和type
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userCheckInfo.getUserId());
            claims.put("userName", userCheckInfo.getUserName());
            claims.put("type", userCheckInfo.getType());
            String jwt = JwtUtils.generateToken(claims);    //生成令牌
            userCheckInfo.setToken(jwt);
            if(userCheckInfo.getType()==0 || userCheckInfo.getType()==1){
                Integer storeId = loginAndLogonMapper.getEmpStoreId(userCheckInfo.getUserId());
                if(storeId!=null){
                    userCheckInfo.setStoreId(storeId);
                }
            }
        }
        return userCheckInfo;
    }

    //注册认证
    @Override
    public UserCheckInfo logon(User user) {
        Integer flag = loginAndLogonMapper.logon(user);
        if(flag==0){
            throw new IllegalArgumentException("注册失败");
        }
        log.info("User: {}", user);
        UserCheckInfo userCheckInfo = loginAndLogonMapper.login(user);
        log.info("userCheckInfo:{}", userCheckInfo);
        //自定义有效载荷——id、name和type
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userCheckInfo.getUserId());
        claims.put("userName", userCheckInfo.getUserName());
        claims.put("type", userCheckInfo.getType());
        String jwt = JwtUtils.generateToken(claims);    //生成令牌
        userCheckInfo.setToken(jwt);
        return userCheckInfo;
    }
}
     