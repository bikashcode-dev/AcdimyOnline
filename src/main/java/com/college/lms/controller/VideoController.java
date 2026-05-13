package com.college.lms.controller;

import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.VideoUploadResponse;
import com.college.lms.service.VideoStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoStorageService videoStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<VideoUploadResponse>> uploadVideo(@RequestParam("file") MultipartFile file) {
        VideoUploadResponse response = videoStorageService.uploadVideo(file);
        return ResponseEntity.ok(ApiResponse.success("Video uploaded successfully", response));
    }
}
