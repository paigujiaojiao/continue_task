package com.example.continuetask.scheduler;

import com.example.continuetask.service.CheckinResetService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class CheckinResetScheduler {
    private final CheckinResetService checkinResetService;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public CheckinResetScheduler(CheckinResetService checkinResetService) {
        this.checkinResetService = checkinResetService;
    }

    /**
     * 每 5 分钟执行一次兜底：下线所有 end_time <= now 且 status=1 的任务，
     * 并执行连续打卡归零逻辑，避免漏单。
     */
    @Scheduled(cron = "${app.scheduler.checkin-reset-cron:0 */5 * * * *}")
    public void resetJob() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            checkinResetService.resetExpiredOnlineTasks(LocalDateTime.now());
        } finally {
            running.set(false);
        }
    }
}

