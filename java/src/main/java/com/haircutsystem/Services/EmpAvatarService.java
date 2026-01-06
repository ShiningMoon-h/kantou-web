package com.haircutsystem.Services;

import org.springframework.web.multipart.MultipartFile;

public interface EmpAvatarService {
    String updateEmpAvatar(Integer workId, MultipartFile file);

    String getEmpAvatar(Integer workId);
}
