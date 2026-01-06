package com.haircutsystem.Controller;

import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.LoginAndLogonService;
import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.UserCheckInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


/**
 * @date 2025-05-09 1:46
 * @description TODO: 登录/注册控制类
 */
@RestController
@Slf4j
public class LoginAndLogonController {

    @Autowired
    private LoginAndLogonService loginAndLogonService;

    //登录请求
    @PostMapping("/Login")
    public Result login(@RequestBody User user) {
        log.info("登录请求");
        UserCheckInfo userCheckInfo = loginAndLogonService.login(user);
        if(userCheckInfo == null) {
            return Result.error("登录失败");
        }
        return Result.success(userCheckInfo);
    }

    //注册请求
    @PostMapping("/Logon")
    public Result logon(@RequestBody User user) {
        log.info("注册请求");
        try {
            UserCheckInfo userCheckInfo = loginAndLogonService.logon(user);
            if (userCheckInfo == null) {
                return Result.error("注册失败，请重试！");
            }
            return Result.success(userCheckInfo);
        }catch (Exception e){
            return Result.error(e.getMessage());
        }
    }
}
     