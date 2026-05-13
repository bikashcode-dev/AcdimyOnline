package com.college.lms.service;

import com.college.lms.dto.request.LiveClassRequest;
import com.college.lms.dto.response.LiveClassResponse;

import java.util.List;

public interface LiveClassService {
    LiveClassResponse startLiveClass(Long educatorId, LiveClassRequest request);
    LiveClassResponse stopLiveClass(Long educatorId, Long liveClassId);
    List<LiveClassResponse> getActiveLiveClasses();
}
