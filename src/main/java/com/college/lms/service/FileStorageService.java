package com.college.lms.service;

import com.college.lms.dto.response.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    FileUploadResponse uploadDocument(MultipartFile file);
}
