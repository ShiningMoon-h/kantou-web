package com.haircutsystem.Services;

import com.haircutsystem.Pojo.Cmt;

import java.util.List;

public interface CmtService {
    Integer addComment(Cmt cmt);

    Integer deleteComment(Integer userId, Integer comId);

    List<Cmt> getComment(Integer userId, Integer storeId, Integer workId, Integer serveId);

    Integer updateComment(Cmt cmt);

    List<Cmt> getAllComment(Integer storeId);
}
