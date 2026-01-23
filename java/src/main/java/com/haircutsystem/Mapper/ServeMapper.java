package com.haircutsystem.Mapper;

import com.haircutsystem.Pojo.Serve;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

import java.util.List;

@Mapper
public interface ServeMapper {

    //新增服务项目
    @Insert("insert into serve(store_id, serve_name, serve_price, serve_time) " +
            "values (#{storeId}, #{serveName}, #{servePrice}, #{serveTime})")
    @Options(useGeneratedKeys = true, keyProperty = "serveId", keyColumn = "serve_id")
    Integer addServe(Serve serve);

    //查询店铺服务项目
    List<Serve> getServe(Integer storeId, Integer serveId);

    //删除服务项目
    @Delete("delete from serve where store_id=#{storeId} and serve_id=#{serveId}")
    Integer deleteServe(Integer storeId, Integer serveId);

    Integer updateServe(Serve serve);

    List<Serve> getEmpServes(Integer workId);
}
