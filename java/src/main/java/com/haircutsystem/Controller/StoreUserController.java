package com.haircutsystem.Controller;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.StoreUserService;
import com.haircutsystem.Pojo.StoreUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * @date 2025-05-23 15:57
 * @description TODO: 店铺会员控制层
 */
@RestController
@Slf4j
public class StoreUserController {

    //注入会员业务层
    @Autowired
    StoreUserService storeUserService;

    //店主新增会员
    @PostMapping("/store/addMem")
    public Result addMember(@RequestBody StoreUser storeUser) {
        log.info("新增会员请求");
        try {
            Integer flag = storeUserService.addMember(storeUser);
            if (flag == 0) {
                log.info("插入语句异常");
                return Result.error("新增失败");
            }
            return Result.success(storeUser);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("新增会员失败", e);
            return Result.error("新增失败，请重试");
        }
    }

    //店主删除会员
    @DeleteMapping("/store/deleteMem/{storeId}/{userId}")
    public Result deleteMember(@PathVariable("storeId") Integer storeId, @PathVariable("userId") Integer userId) {
        log.info("店主删除会员");
        List<StoreUser> storeUser = storeUserService.getMembers(storeId, userId);
        if(storeUser.isEmpty()) {
            return Result.error("错误，查询不到该会员");
        }
        Integer flag = storeUserService.deleteMember(storeId, userId);
        if (flag == 0) {
            log.info("删除语句执行失败");
            return Result.error("删除失败");
        }
        return Result.success(storeUser.get(0));
    }

    //查看会员信息
    @GetMapping({"/store/getMembers/{storeId}/{userId}", "/store/getMembers/{storeId}"})
    public Result getMembers(@PathVariable("storeId") Integer storeId, @PathVariable(required = false, name = "userId") Integer userId) {
        log.info("查询会员请求");
        List<StoreUser> storeMembers = storeUserService.getMembers(storeId, userId);
        if(storeMembers.isEmpty()) {
            return Result.error("查询结果为空");
        }
        return Result.success(storeMembers);
    }

    //修改会员信息
    @PutMapping("/store/updateMember")
    public Result updateMember(@RequestBody StoreUser storeUser) {
        log.info("修改会员信息请求");
        StoreUser storeUser1 = storeUserService.updateMember(storeUser);
        if (storeUser1 == null) {
            return Result.error("更新失败");
        }
        return Result.success(storeUser1);
    }

}
     