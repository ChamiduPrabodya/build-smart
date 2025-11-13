package com.buildsmart.service;

import com.buildsmart.entity.ActivityLog;
import com.buildsmart.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {
    private final ActivityLogRepository activityLogRepo;

    public void log(Long userId, String username, String action, String description) {
        ActivityLog log = new ActivityLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setDescription(description);
        log.setCreatedAt(LocalDateTime.now());
        activityLogRepo.save(log);
    }

    public List<ActivityLog> getLogsByUser(Long userId) {
        return activityLogRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Page<ActivityLog> getAllLogs(Pageable pageable) {
        return activityLogRepo.findAllByOrderByCreatedAtDesc(pageable);
    }

    public List<ActivityLog> getLogsByDateRange(LocalDateTime start, LocalDateTime end) {
        return activityLogRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }
}
