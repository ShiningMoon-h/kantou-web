package com.haircutsystem.Mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EmpAvatarMapper {

    @Delete("delete from avatar where id=#{workId} and type=2")
    int deleteEmpAvatar(Integer workId);

    @Insert("insert into avatar(type, id, cnt, url) VALUES (2, #{workId}, 0, #{avatarUrl})")
    int insertEmpAvatar(Integer workId, String avatarUrl);

    @Select("select url from avatar where id=#{workId} and type=2")
    String getEmpAvatar(Integer workId);
}
     