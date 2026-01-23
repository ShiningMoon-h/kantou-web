package com.haircutsystem.Mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StorePicturesMapper {

    //存储店铺头像url
    @Insert("insert into avatar(type, id, cnt, url) VALUES (3, #{storeId}, 0, #{avatarUrl})")
    int addStoreAvatarUrl(Integer storeId, String avatarUrl);

    //根据id找url
    @Select("SELECT url FROM avatar WHERE id = #{storeId} and type=3")
    String selectByStoreId(Integer storeId);

    //删除店铺头像
    @Delete("delete from avatar where id=#{storeId} and type=3")
    int deleteStoreAvatar(Integer storeId);

    //店铺图片插入数据库
    void uploadStorePictures(Integer storeId, List<String> urls);

    //查询该店所有展示图片
    @Select("select url from avatar where type=5 and id=#{storeId}")
    List<String> getAllStorePictures(Integer storeId);

    //删除该店所有展示图片
    @Delete("delete from avatar where id=#{storeId} and type=5")
    void deleteStoreAllPictures(Integer storeId);

    //删除该店部分展示图片
    void deleteStorePictures(List<String> urls);
}
