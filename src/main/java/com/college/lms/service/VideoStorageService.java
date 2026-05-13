package com.college.lms.service;

import com.college.lms.dto.response.VideoUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface VideoStorageService {
    VideoUploadResponse uploadVideo(MultipartFile file);
}
