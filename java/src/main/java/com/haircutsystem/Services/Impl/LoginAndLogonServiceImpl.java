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

    /**
     * 内部登录逻辑：
     * 1. 如果传入了 userId，则优先按 userId + 密码查询
     * 2. 如果查不到，并且有 userName，则再按 userName + 密码查询
     * 这样可以同时支持「用户ID登录」和「用户名登录」，且不怕用户名是纯数字
     */
    private UserCheckInfo doLogin(User user) {
        UserCheckInfo userCheckInfo = null;
        // 1. 先按用户ID查
        if (user.getUserId() != null) {
            userCheckInfo = loginAndLogonMapper.loginById(user);
        }
        // 2. 查不到再按用户名查（避免用户名为空或全空格）
        if (userCheckInfo == null && user.getUserName() != null && !"".equals(user.getUserName().trim())) {
            userCheckInfo = loginAndLogonMapper.loginByName(user);
        }
        return userCheckInfo;
    }

    //登录认证
    @Override
    public UserCheckInfo login(User user) {
        UserCheckInfo userCheckInfo = doLogin(user);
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
        // 注册前先检查用户名是否已存在
        if (user.getUserName() != null && !user.getUserName().trim().isEmpty()) {
            Integer count = loginAndLogonMapper.checkUserNameExists(user.getUserName().trim());
            if (count != null && count > 0) {
                throw new IllegalArgumentException("用户名已存在，请使用其他用户名");
            }
        }
        
        Integer flag = loginAndLogonMapper.logon(user);
        if(flag==0){
            throw new IllegalArgumentException("注册失败");
        }
        log.info("User: {}", user);
        // 注册后再根据用户ID/用户名查询一次，获取完整的登录信息
        UserCheckInfo userCheckInfo = doLogin(user);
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
     