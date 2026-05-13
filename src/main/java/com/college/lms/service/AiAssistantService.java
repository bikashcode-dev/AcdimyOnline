package com.college.lms.service;

import com.college.lms.dto.request.AiAssistRequest;
import com.college.lms.dto.response.AiAssistResponse;

public interface AiAssistantService {

    AiAssistResponse assist(AiAssistRequest request);
}
