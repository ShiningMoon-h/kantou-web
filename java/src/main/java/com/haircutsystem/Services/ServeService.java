package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Serve;

import java.util.List;

public interface ServeService {
    Integer addServe(Serve serve);

    List<Serve> getServe(Integer storeId, Integer serveId);

    Integer deleteServe(Integer storeId, Integer serveId);

    List<Serve> updateServe(Serve serve);

    List<Serve> getEmpServes(Integer workId);
}
