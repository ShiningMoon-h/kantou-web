package com.haircutsystem.Services;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CmtPictureService {
    List<String> uploadCmtPictures(Integer comId, List<MultipartFile> pictures);

    void deleteCmtPictures(Integer comId);

    List<String> getPicturesByComId(Integer comId);

    void updateCmtPictures(Integer comId, List<MultipartFile> pictures, List<String> oldUrls);
}
