package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.StoreUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StoreUserMapper {


    //插入会员表
    Integer addMember(StoreUser storeMember);

    //删除会员表内容
    @Delete("delete from store_user where store_id=#{storeId} and user_id=#{userId}")
    Integer deleteMember(Integer storeId, Integer userId);

    //查询会员表
    List<StoreUser> getMembers(Integer storeId, Integer userId);

    //更新会员表
    Integer updateMember(StoreUser storeUser);
}
     