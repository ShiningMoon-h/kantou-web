package com.haircutsystem.Mapper;


import com.haircutsystem.Pojo.Employee;
import com.haircutsystem.Pojo.Store;
import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.WorkServe;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StoreMapper {

    //新增店铺
    @Insert("insert into store(store_name, store_address) values(#{storeName}, #{storeAddress})")
    @Options(useGeneratedKeys = true, keyProperty = "storeId", keyColumn = "store_id")
    Integer addStore(Store store);

    //创建店铺时添加店主
    @Insert("insert into employee(work_id, store_id, work_name, work_gender, work_status, type) values(#{user.userId}, #{storeId}, #{user.userName}, #{user.userGender}, 1, #{user.type})")
    Integer addBoss(User user, Integer storeId);

    //查询店铺
    @Select("select store_id, store_name, store_address from store where store_id=#{storeId}")
    Store getStoreByStoreId(Integer storeId);

    //根据店铺号删除店铺
    @Delete("delete from store where store_id=#{storeId}")
    Integer deleteStore(Integer storeId);

    //修改店铺信息
    @Update("update store set store_name=#{storeName}, store_address=#{storeAddress} where store_id=#{storeId}")
    Integer updateStore(Store store);

    //店主新增店员
    Integer addEmp(User user, Integer storeId);

    //查询店铺员工
    List<Employee> getEmp(Integer storeId, Integer workId);

    //根据员工工作号和店铺号删除员工
    @Delete("delete from employee where store_id=#{storeId} and work_id=#{workId}")
    Integer deleteEmp(Integer workId, Integer storeId);

    //向员工-服务表中添加数据
    @Insert("insert into work_serve(work_id, serve_id) values (#{workId}, #{serveId})")
    Integer addServeToEmployee(WorkServe workServe);

    //从员工-服务表中删除数据
    @Delete("delete from work_serve where serve_id=#{serveId} and work_id=#{workId}")
    Integer deleteServeToEmployee(WorkServe workServe);

    //店主删除评论表中内容
    @Delete("delete from cmt where store_id=#{storeId} and com_id=#{comId}")
    Integer deleteComByStore(Integer storeId, Integer comId);

    //查询店铺表和图片表
    List<Store> getAllStore();

    //判断是否在员工表中
    @Select("select work_id, store_id from employee where work_id=#{userId}")
    Employee checkUserIsEmp(Integer userId);
}
