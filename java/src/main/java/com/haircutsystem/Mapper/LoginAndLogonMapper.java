package com.haircutsystem.Mapper;


import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.UserCheckInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LoginAndLogonMapper {

    @Select("select user_id, user_name, type from user where user_id=#{userId} and user_pwd=#{userPwd}")
    UserCheckInfo login(User user);

    @Insert("insert into user(user_name,user_pwd,type) values (#{userName},#{userPwd},#{type})")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "user_id")
    Integer logon(User user);

    @Select("select store_id from employee where work_id=#{userId}")
    Integer getEmpStoreId(Integer userId);
}
