package com.haircutsystem.Mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CmtPictureMapper {
    //评论图片url插入数据库
    Integer uploadCmtPictures(Integer comId, List<String> urls);

    //查询对应评论号的数据库记录
    @Select("select url from avatar where id=#{comId} and type=4")
    List<String> getCmtPicturesByComId(Integer comId);

    //删除对应评论号的数据库记录
    @Delete("delete from avatar where id=#{comId} and type=4")
    Integer deleteCmtPicturesByComId(Integer comId);

    //根据url删除数据库记录
    int deleteCmtPicturesByUrls(List<String> notExistUrls);
}
     