package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.Cmt;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CmtMapper {

    //插入评论表
    @Insert("insert into cmt(store_id, work_id, user_id, serve_id, com_info, com_time, com_level, order_id)" +
            "values (#{storeId}, #{workId}, #{userId}, #{serveId}, #{comInfo}, #{comTime}, #{comLevel}, #{orderId})")
    @Options(useGeneratedKeys = true, keyColumn = "com_id", keyProperty = "comId")
    void addComment(Cmt cmt);

    //删除评论表
    @Delete("delete from cmt where com_id=#{comId} and user_id=#{userId}")
    Integer deleteComment(Integer userId, Integer comId);

    //查询评论表
    List<Cmt> getComment(Integer userId, Integer storeId, Integer workId, Integer serveId);

    //修改评论表
    @Update("update cmt set com_level=#{comLevel}, com_time=#{comTime}, com_info=#{comInfo} where com_id=#{comId}")
    Integer updateComment(Cmt cmt);

    //查询评论表
    List<Cmt> getAllComment(Integer storeId);

    //根据订单号查询对应评论
    @Select("select com_id, store_id, work_id from cmt where order_id=#{orderId}")
    Cmt getCommentByOrderId(Integer orderId);
}
