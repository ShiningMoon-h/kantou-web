package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.CmtPictureMapper;
import com.haircutsystem.Services.CmtPictureService;
import com.haircutsystem.Utils.AliyunOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @date 2025-06-07 23:54
 * @description TODO: 评论图片业务层
 */
@Service
@Slf4j
public class CmtPictureServiceImpl implements CmtPictureService {

    @Autowired
    private CmtPictureMapper cmtPictureMapper;

    @Value("${oss.bucket-name}")
    private String bucketName;
    @Value("${oss.endpoint}")
    private String endpoint;

    //上传评论图片
    @Transactional
    @Override
    public List<String> uploadCmtPictures(Integer comId, List<MultipartFile> pictures) {
        try{
            for (MultipartFile picture : pictures) {
                if (!picture.getContentType().startsWith("image/")) {
                    throw new IllegalArgumentException("只允许上传图片文件");
                }
            }
            // 上传到OSS
            List<String> urls = new ArrayList<>();
            for (MultipartFile picture : pictures) {
                String avatarUrl = AliyunOSSUtils.upload(
                        endpoint,
                        bucketName,
                        picture.getBytes(),
                        picture.getOriginalFilename()
                );
                urls.add(avatarUrl);
            }
            //更新数据库
            Integer flag = cmtPictureMapper.uploadCmtPictures(comId, urls);
            if (flag != urls.size()) {
                throw new IllegalArgumentException("插入数据库异常");
            }
            return cmtPictureMapper.getCmtPicturesByComId(comId);
        }catch (Exception e){
            throw new RuntimeException("服务器内部异常");
        }
    }

    //删除评论图片
    @Override
    @Transactional
    public void deleteCmtPictures(Integer comId) {
        try {
            //1.查询所有图片的url
            List<String> urls = cmtPictureMapper.getCmtPicturesByComId(comId);
            //url为空时代表该评论无图片
            if (urls == null || urls.isEmpty()) {
                return;
            }
            //2.删除数据库中的记录
            Integer flag = cmtPictureMapper.deleteCmtPicturesByComId(comId);
            if (flag != urls.size()) {
                throw new IllegalArgumentException("数据库异常");
            }
            //3.取文件名称，用于删除阿里云数据
            List<String> pNames = new ArrayList<>();
            for (String url : urls) {
                int lastIndex = url.lastIndexOf("/");
                pNames.add(url.substring(lastIndex + 1));
            }
            if (!pNames.isEmpty()) {
                AliyunOSSUtils.delete(endpoint, bucketName, pNames);
            }
        } catch (Exception e) {
            throw new RuntimeException("服务器内部异常");
        }
    }

    //查询评论图片
    @Override
    public List<String> getPicturesByComId(Integer comId) {
        return cmtPictureMapper.getCmtPicturesByComId(comId);
    }

    //修改评论图片
    @Transactional
    @Override
    public void updateCmtPictures(Integer comId, List<MultipartFile> pictures, List<String> oldUrls) {
        try {
            // 1. 删除旧图片
            if (oldUrls != null && !oldUrls.isEmpty()) {
                if (cmtPictureMapper.deleteCmtPicturesByUrls(oldUrls) != oldUrls.size()) {
                    throw new RuntimeException("删除旧图片失败");
                }
                // 从 OSS 删除文件
                List<String> pNames = oldUrls.stream()
                        .map(url -> url.substring(url.lastIndexOf("/") + 1))
                        .collect(Collectors.toList());
                AliyunOSSUtils.delete(endpoint, bucketName, pNames);
            }

            // 2. 上传新图片（仅当 pictures 非空时）
            if (pictures != null && !pictures.isEmpty()) {
                // 验证文件类型
                for (MultipartFile picture : pictures) {
                    if (!picture.getContentType().startsWith("image/")) {
                        throw new IllegalArgumentException("只允许上传图片文件");
                    }
                }
                // 上传到 OSS
                List<String> newUrls = pictures.stream()
                        .map(picture -> {
                            try {
                                return AliyunOSSUtils.upload(
                                        endpoint,
                                        bucketName,
                                        picture.getBytes(),
                                        picture.getOriginalFilename()
                                );
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        })
                        .collect(Collectors.toList());
                // 插入数据库
                cmtPictureMapper.uploadCmtPictures(comId, newUrls);
            }
        } catch (Exception e) {
            throw new RuntimeException("更新图片失败: " + e.getMessage());
        }
    }
}
     