package com.haircutsystem.Services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface StorePicturesService {

    /**
     * 更新store头像URL
     *
     * @param storeId 用户ID
     * @param file    头像URL
     * @return
     */
    String addStoreAvatar(Integer storeId, MultipartFile file);

    /**
     * 获取store头像URL
     * @param storeId 用户ID
     * @return 头像URL
     */
    String getStoreAvatar(Integer storeId);

    //上传店铺展示图片
    List<String> uploadStorePictures(Integer storeId, List<MultipartFile> pictures);

    //删除店铺展示图片
    void deleteStorePictures(Integer storeId, List<String> urls);

    //查询店铺展示图片
    List<String> getAllStorePictures(Integer storeId);

    //修改店铺展示图片
    List<String> updateStorePictures(Integer storeId, List<String> oldUrls, List<MultipartFile> pictures);
}
