package com.ahn.ticketing.web.scheduler;

import com.ahn.ticketing.jpa.ticket.repository.ConcertRepository;
import com.ahn.ticketing.web.service.QueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 대기열 상태를 주기적으로 업데이트하는 스케줄러
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class QueueScheduler {

    private final QueueService queueService;
    private final ConcertRepository concertRepository;

    /**
     * DB에서 설정된 동시 접속 가능 인원 수(maxConcurrentUsers)만큼 
     * 10초마다 대기열에서 진입 허용 상태로 전환합니다.
     */
    @Scheduled(fixedDelay = 10000)
    public void allowUsers() {
        // DB에서 설정값 조회 (없을 경우 기본값 100 적용)
        int maxAllowCount = concertRepository.findLatestMaxConcurrentUsers().orElse(100);
        
        log.info("대기열 진입 허용 프로세스 시작 - 허용 인원: {}명", maxAllowCount);
        queueService.allowEntry(maxAllowCount);
    }
}
