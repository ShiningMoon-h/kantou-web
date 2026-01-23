package com.haircutsystem.Mapper;

import org.apache.ibatis.annotations.*;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface UserAvatarMapper {

    /**
     * 上传用户头像URL
     * @param userId 用户ID
     * @param avatarUrl 头像URL
     * @return 影响的行数
     */
    int insertUserAvatarUrl(Integer userId, String avatarUrl);

    /**
     * 根据用户ID查询用户当前头像
     * @param userId 用户ID
     * @return 用户实体
     */
    String getAvatarByUserId(Integer userId);

    //获取用户所有头像
    List<HashMap<Integer, String>> getAllAvatarByUserId(Integer userId);
}
