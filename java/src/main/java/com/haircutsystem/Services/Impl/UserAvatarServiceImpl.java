package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.UserAvatarMapper;
import com.haircutsystem.Services.UserAvatarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

/**
 * @date 2025-06-06 1:56
 * @description TODO: 用户头像业务层
 */
@Service
public class UserAvatarServiceImpl implements UserAvatarService {

    @Autowired
    UserAvatarMapper userAvatarMapper;

    @Override
    @Transactional
    public void insertUserAvatar(Integer userId, String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) {
            throw new IllegalArgumentException("头像URL不能为空");
        }

        int affectedRows = userAvatarMapper.insertUserAvatarUrl(userId, avatarUrl);
        if (affectedRows == 0) {
            throw new RuntimeException("用户不存在或更新失败");
        }
    }

    @Override
    public String getAvatarByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }

        String url = userAvatarMapper.getAvatarByUserId(userId);
        return url;
    }

    @Override
    public List<HashMap<Integer, String>> getAllAvatarByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID不合法");
        }
        List<HashMap<Integer, String>> urls = userAvatarMapper.getAllAvatarByUserId(userId);
        return urls;
    }

}
     