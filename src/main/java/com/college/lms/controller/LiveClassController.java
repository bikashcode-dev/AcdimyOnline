package com.college.lms.controller;

import com.college.lms.dto.request.LiveClassRequest;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.dto.response.LiveClassResponse;
import com.college.lms.service.LiveClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/live")
@RequiredArgsConstructor
public class LiveClassController {

    private final LiveClassService liveClassService;

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<LiveClassResponse>> startLive(
            @RequestParam Long educatorId,
            @Valid @RequestBody LiveClassRequest request) {
        LiveClassResponse response = liveClassService.startLiveClass(educatorId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Live class started successfully", response));
    }

    @PostMapping("/stop/{id}")
    public ResponseEntity<ApiResponse<LiveClassResponse>> stopLive(
            @PathVariable Long id,
            @RequestParam Long educatorId) {
        return ResponseEntity.ok(ApiResponse.success("Live class stopped successfully",
                liveClassService.stopLiveClass(educatorId, id)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<LiveClassResponse>>> getActiveLiveClasses() {
        return ResponseEntity.ok(ApiResponse.success("Active live classes fetched",
                liveClassService.getActiveLiveClasses()));
    }
}
