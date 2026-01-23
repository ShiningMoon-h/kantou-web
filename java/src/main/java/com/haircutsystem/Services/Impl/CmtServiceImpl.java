package com.haircutsystem.Services.Impl;

import com.haircutsystem.Pojo.Cmt;
import com.haircutsystem.Mapper.CmtMapper;
import com.haircutsystem.Services.CmtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @date 2025-05-25 19:46
 * @description TODO: 评论类业务层
 */
@Service
@Slf4j
public class CmtServiceImpl implements CmtService {

    //注入评论类数据层
    @Autowired
    CmtMapper cmtMapper;

    //用户发表评论
    @Override
    public Integer addComment(Cmt cmt) {
        try {
            Cmt cmt1 = cmtMapper.getCommentByOrderId(cmt.getOrderId());
            if (cmt1 != null) {
                throw new IllegalArgumentException("订单已有评论，无法重复评论");
            }
            cmtMapper.addComment(cmt);
            return cmt.getComId();
        }catch (Exception e) {
            log.error("评论插入语句执行失败");
            throw new IllegalArgumentException("发表评论失败");
        }
    }

    //用户删除评论
    @Override
    public Integer deleteComment(Integer userId, Integer comId) {
        return cmtMapper.deleteComment(userId, comId);
    }

    //用户查询评论
    @Override
    public List<Cmt> getComment(Integer userId, Integer storeId, Integer workId, Integer serveId) {
        return cmtMapper.getComment(userId, storeId, workId, serveId);
    }

    //用户修改评论
    @Override
    public Integer updateComment(Cmt cmt) {
        return cmtMapper.updateComment(cmt);
    }

    //用户查看店铺所有评论
    @Override
    public List<Cmt> getAllComment(Integer storeId) {
        return cmtMapper.getAllComment(storeId);
    }

}
     