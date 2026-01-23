package com.haircutsystem.Services.Impl;

import com.haircutsystem.Mapper.EmpAvatarMapper;
import com.haircutsystem.Services.EmpAvatarService;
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
 * @date 2025-06-06 17:24
 * @description TODO: 员工工作头像业务层
 */
@Slf4j
@Service
public class EmpAvatarServiceImpl implements EmpAvatarService {

    @Autowired
    EmpAvatarMapper empAvatarMapper;

    @Value("${oss.bucket-name}")
    private String bucketName;
    @Value("${oss.endpoint}")
    private String endpoint;

    //员工上传头像
    @Override
    @Transactional
    public String updateEmpAvatar(Integer workId, MultipartFile file) {
        try {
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
            if (avatarUrl.isBlank()) {
                throw new IllegalArgumentException("头像URL不能为空");
            }
            //获取员工旧工作头像
            String oldUrl = empAvatarMapper.getEmpAvatar(workId);

            int affectedRows=0;
            //有旧头像时
            if (oldUrl != null && !oldUrl.isEmpty()) {
                //员工有旧头像时
                //先删除数据库中员工旧工作头像
                affectedRows = empAvatarMapper.deleteEmpAvatar(workId);
                //取图片名
                List<String> pNames = new ArrayList<>();
                pNames.add(oldUrl.substring(oldUrl.lastIndexOf("/") + 1));
                //删除oss数据
                AliyunOSSUtils.delete(endpoint, bucketName, pNames);
            }
            //插入新工作头像
            affectedRows += empAvatarMapper.insertEmpAvatar(workId, avatarUrl);
            if (affectedRows < 1) {
                throw new RuntimeException("更新失败");
            }
            return avatarUrl;
        } catch (Exception e) {
            throw new RuntimeException("上传失败");
        }
    }

    //获取员工工作头像
    @Override
    public String getEmpAvatar(Integer workId) {
        String url = empAvatarMapper.getEmpAvatar(workId);
        if (url == null || url.isBlank()) {
            log.info("员工 {} 未上传工作头像, 返回默认头像", workId);
            return "https://cqupt-databasecompetetion.oss-cn-chengdu.aliyuncs.com/AvatarDefault.png";
        }
        return url;
    }
}
     