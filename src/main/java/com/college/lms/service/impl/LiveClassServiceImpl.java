package com.college.lms.service.impl;

import com.college.lms.dto.request.LiveClassRequest;
import com.college.lms.dto.response.LiveClassResponse;
import com.college.lms.entity.LiveClass;
import com.college.lms.entity.User;
import com.college.lms.exception.BadRequestException;
import com.college.lms.exception.ResourceNotFoundException;
import com.college.lms.repository.LiveClassRepository;
import com.college.lms.repository.UserRepository;
import com.college.lms.service.LiveClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LiveClassServiceImpl implements LiveClassService {

    private final LiveClassRepository liveClassRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public LiveClassResponse startLiveClass(Long educatorId, LiveClassRequest request) {
        User educator = getEducator(educatorId);

        if (liveClassRepository.findByTeacherAndIsLiveTrue(educator).isPresent()) {
            throw new BadRequestException("You already have an active live class");
        }

        LiveClass liveClass = LiveClass.builder()
                .teacher(educator)
                .teacherName(educator.getName())
                .title(request.getTitle())
                .description(request.getDescription())
                .subject(request.getSubject())
                .liveUrl(request.getLiveUrl())
                .isLive(true)
                .createdAt(LocalDateTime.now())
                .build();

        return LiveClassResponse.from(liveClassRepository.save(liveClass));
    }

    @Transactional
    @Override
    public LiveClassResponse stopLiveClass(Long educatorId, Long liveClassId) {
        User educator = getEducator(educatorId);
        LiveClass liveClass = liveClassRepository.findById(liveClassId)
                .orElseThrow(() -> new ResourceNotFoundException("Live class not found with id: " + liveClassId));

        if (!liveClass.getTeacher().getId().equals(educator.getId())) {
            throw new BadRequestException("You can stop only your own live class");
        }

        liveClass.setLive(false);
        return LiveClassResponse.from(liveClassRepository.save(liveClass));
    }

    @Transactional(readOnly = true)
    @Override

    public List<LiveClassResponse> getActiveLiveClasses() {
        return liveClassRepository.findByIsLiveTrueOrderByCreatedAtDesc().stream()
                .map(LiveClassResponse::from)
                .collect(Collectors.toList());
    }

    private User getEducator(Long educatorId) {
        User user = userRepository.findById(educatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + educatorId));
        if (user.getRole() != User.Role.EDUCATOR) {
            throw new BadRequestException("Only educators can manage live classes");
        }
        return user;
    }
}
