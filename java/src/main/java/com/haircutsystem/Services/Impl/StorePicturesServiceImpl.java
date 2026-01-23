package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.StorePicturesMapper;
import com.haircutsystem.Pojo.Result;
import com.haircutsystem.Services.StorePicturesService;
import com.haircutsystem.Utils.AliyunOSSUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @date 2025-06-06 10:54
 * @description TODO: 店铺头像业务层
 */
@Service
@Slf4j
public class StorePicturesServiceImpl implements StorePicturesService {

    @Autowired
    private StorePicturesMapper storePicturesMapper;

    @Value("${oss.bucket-name}")
    private String bucketName;

    @Value("${oss.endpoint}")
    private String endpoint;

    @Override
    @Transactional
    public String addStoreAvatar(Integer storeId, MultipartFile file) {
        try {
            if (storeId == null || storeId <= 0) {
                throw new IllegalArgumentException("店铺ID不合法");
            }

            // 验证文件类型
            if (!file.getContentType().startsWith("image/")) {
                throw new IllegalArgumentException("只允许上传图片文件");
            }

            // 上传到OSS
            String avatarUrl = AliyunOSSUtils.upload(
                    endpoint,
                    bucketName,
                    file.getBytes(),
                    file.getOriginalFilename()
            );

            if (avatarUrl.isEmpty() || avatarUrl == null) {
                throw new IllegalArgumentException("头像URL不能为空");
            }
            int affectedRows = storePicturesMapper.deleteStoreAvatar(storeId);
            affectedRows += storePicturesMapper.addStoreAvatarUrl(storeId, avatarUrl);
            if (affectedRows < 1) {
                throw new RuntimeException("更新失败");
            }
            return avatarUrl;
        }catch (Exception e) {
            throw new RuntimeException("服务器内部错误");
        }
    }

    @Override
    public String getStoreAvatar(Integer storeId) {
        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException("店铺ID不合法");
        }
        String storeAvatarUrl = storePicturesMapper.selectByStoreId(storeId);
        if (storeAvatarUrl == null || storeAvatarUrl.isBlank()) {
            log.info("该店铺无上传头像，返回默认头像");
            return "https://cqupt-databasecompetetion.oss-cn-chengdu.aliyuncs.com/StoreDefault.png";
        }
        return storeAvatarUrl;
    }

    @Transactional
    @Override
    public List<String> uploadStorePictures(Integer storeId, List<MultipartFile> pictures) {
        try {
            if (storeId == null || storeId <= 0) {
                throw new IllegalArgumentException("店铺ID不合法");
            }
            // 验证文件类型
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
            storePicturesMapper.uploadStorePictures(storeId, urls);
            return urls;
        } catch (Exception e) {
            throw new RuntimeException("服务器内部错误");
        }
    }

    @Transactional
    @Override
    public void deleteStorePictures(Integer storeId, List<String> urls) {
        try{
            if(urls == null || urls.isEmpty()){
                log.info("删除 {} 店铺的所有图片", storeId);
                //查询该店铺所有的展示图片
                urls = storePicturesMapper.getAllStorePictures(storeId);
                storePicturesMapper.deleteStoreAllPictures(storeId);
            }else {
                storePicturesMapper.deleteStorePictures(urls);
            }
            //取文件名称，用于删除阿里云数据
            List<String> pNames = new ArrayList<>();
            for (String url : urls) {
                int lastIndex = url.lastIndexOf("/");
                pNames.add(url.substring(lastIndex + 1));
            }
            AliyunOSSUtils.delete(endpoint, bucketName, pNames);
        } catch (Exception e) {
            throw new RuntimeException("服务器内部错误");
        }
    }

    @Override
    public List<String> getAllStorePictures(Integer storeId) {
        return storePicturesMapper.getAllStorePictures(storeId);
    }

    @Transactional
    @Override
    public List<String> updateStorePictures(Integer storeId, List<String> urls, List<MultipartFile> pictures) {
        try{
            //1.查询该店铺所有图片的url
            List<String> oldUrls = storePicturesMapper.getAllStorePictures(storeId);
            //2.查询出修改后不存在的图片
            List<String> notExistUrls = new ArrayList<>();
            for (String url : urls){
                if (!oldUrls.contains(url)) {
                    notExistUrls.add(url);
                }
            }
            // 验证文件类型
            for (MultipartFile picture : pictures) {
                if (!picture.getContentType().startsWith("image/")) {
                    throw new IllegalArgumentException("只允许上传图片文件");
                }
            }
            // 上传到OSS
            List<String> newUrls = new ArrayList<>();
            for (MultipartFile picture : pictures) {
                String avatarUrl = AliyunOSSUtils.upload(
                        endpoint,
                        bucketName,
                        picture.getBytes(),
                        picture.getOriginalFilename()
                );
                newUrls.add(avatarUrl);
            }
            //更新数据库
            storePicturesMapper.uploadStorePictures(storeId, newUrls);
        } catch (Exception e) {
            throw new RuntimeException("服务器内部错误");
        }
        List<String> newUrls = storePicturesMapper.getAllStorePictures(storeId);
        return newUrls;
    }

}
     