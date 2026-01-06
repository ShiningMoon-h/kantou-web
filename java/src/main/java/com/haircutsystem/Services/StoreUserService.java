package com.haircutsystem.Services;

import com.haircutsystem.Pojo.StoreUser;

import java.util.List;

public interface StoreUserService {
    Integer addMember(StoreUser storeMember);

    Integer deleteMember(Integer storeId, Integer userId);

    List<StoreUser> getMembers(Integer storeId, Integer userId);

    StoreUser updateMember(StoreUser storeUser);
}
