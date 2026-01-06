package com.haircutsystem.Services;

import java.util.HashMap;
import java.util.List;

public interface UserAvatarService {

    /**
     * 上传用户头像URL
     * @param userId 用户ID
     * @param avatarUrl 头像URL
     */
    void insertUserAvatar(Integer userId, String avatarUrl);

    /**
     * 获取用户头像URL
     * @param userId 用户ID
     * @return 头像URL
     */
    String getAvatarByUserId(Integer userId);

    //用户查询历史头像
    List<HashMap<Integer, String>> getAllAvatarByUserId(Integer userId);
}
