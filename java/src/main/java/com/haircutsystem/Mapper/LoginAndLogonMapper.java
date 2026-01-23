package com.haircutsystem.Mapper;


import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.UserCheckInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LoginAndLogonMapper {

    // 按用户ID登录
    @Select("select user_id, user_name, type from user " +
            "where user_id=#{userId} and user_pwd=#{userPwd}")
    UserCheckInfo loginById(User user);

    // 按用户名登录（支持用户名为纯数字的情况）
    @Select("select user_id, user_name, type from user " +
            "where user_name=#{userName} and user_pwd=#{userPwd}")
    UserCheckInfo loginByName(User user);

    // 检查用户名是否已存在
    @Select("select count(*) from user where user_name=#{userName}")
    Integer checkUserNameExists(String userName);

    // 检查用户名是否已存在（排除指定用户ID，用于修改用户名时检查）
    @Select("select count(*) from user where user_name=#{userName} and user_id != #{userId}")
    Integer checkUserNameExistsExcludeUserId(String userName, Integer userId);

    // 根据用户名查询用户ID
    @Select("select user_id from user where user_name=#{userName}")
    Integer getUserIdByName(String userName);

    @Insert("insert into user(user_name,user_pwd,type) values (#{userName},#{userPwd},#{type})")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "user_id")
    Integer logon(User user);

    @Select("select store_id from employee where work_id=#{userId}")
    Integer getEmpStoreId(Integer userId);
}
