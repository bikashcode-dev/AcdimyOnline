package com.college.lms.controller;

import com.college.lms.dto.request.AiAssistRequest;
import com.college.lms.dto.response.AiAssistResponse;
import com.college.lms.dto.response.ApiResponse;
import com.college.lms.service.AiAssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    @PostMapping("/assist")
    public ResponseEntity<ApiResponse<AiAssistResponse>> assist(@Valid @RequestBody AiAssistRequest request) {
        AiAssistResponse response = aiAssistantService.assist(request);
        return ResponseEntity.ok(ApiResponse.success("AI helper response generated", response));
    }
}
