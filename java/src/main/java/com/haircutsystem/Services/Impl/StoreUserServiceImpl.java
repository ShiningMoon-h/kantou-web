package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.StoreUserMapper;
import com.haircutsystem.Mapper.LoginAndLogonMapper;
import com.haircutsystem.Services.StoreUserService;
import com.haircutsystem.Pojo.StoreUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @date 2025-05-23 15:59
 * @description TODO: 店铺会员业务层
 */
@Service
@Slf4j
public class StoreUserServiceImpl implements StoreUserService {

    //注入会员管理数据层
    @Autowired
    StoreUserMapper storeUserMapper;

    @Autowired
    LoginAndLogonMapper loginAndLogonMapper;

    //新增会员
    @Override
    public Integer addMember(StoreUser storeUser) {
        // 支持通过用户名添加会员：如果未提供 userId，但提供了 userName，则先查询 userId
        if ((storeUser.getUserId() == null || storeUser.getUserId() == 0)
                && storeUser.getUserName() != null
                && !storeUser.getUserName().trim().isEmpty()) {
            Integer userId = loginAndLogonMapper.getUserIdByName(storeUser.getUserName().trim());
            if (userId == null) {
                throw new IllegalArgumentException("用户名不存在，无法添加会员");
            }
            storeUser.setUserId(userId);
        }
        if (storeUser.getUserId() == null || storeUser.getUserId() == 0) {
            throw new IllegalArgumentException("请提供有效的用户ID或用户名");
        }
        return storeUserMapper.addMember(storeUser);
    }

    //删除会员
    @Override
    public Integer deleteMember(Integer storeId, Integer userId) {
        return storeUserMapper.deleteMember(storeId, userId);
    }

    //查询会员
    @Override
    public List<StoreUser> getMembers(Integer storeId, Integer userId) {
        return storeUserMapper.getMembers(storeId, userId);
    }

    //更新会员信息
    @Override
    @Transactional
    public StoreUser updateMember(StoreUser storeUser) {
        Integer flag = storeUserMapper.updateMember(storeUser);
        if (flag == 0) {
            log.info("更新语句执行失败");
            return null;
        }
        List<StoreUser> members = storeUserMapper.getMembers(storeUser.getStoreId(), storeUser.getUserId());
        if (members.isEmpty()){
            return null;
        }
        return members.get(0);
    }
}
     