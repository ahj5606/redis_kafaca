package com.ahn.ticketing.web.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Redis를 이용한 대기열 관리 서비스
 */
@Service
@RequiredArgsConstructor
public class QueueService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String QUEUE_KEY = "ticketing:queue";
    private static final String PROCEED_KEY = "ticketing:proceed";

    /**
     * 대기열에 진입
     * @param userId 사용자 ID
     * @return 현재 대기 순번
     */
    public Long joinQueue(String userId) {
        long timestamp = System.currentTimeMillis();
        // Sorted Set을 사용하여 가입 시간에 따른 순서 보장
        redisTemplate.opsForZSet().add(QUEUE_KEY, userId, timestamp);
        return getRank(userId);
    }

    /**
     * 현재 대기 순번 조회
     * @param userId 사용자 ID
     * @return 대기 순번 (0부터 시작하므로 +1 해서 반환하는 것이 직관적)
     */
    public Long getRank(String userId) {
        Long rank = redisTemplate.opsForZSet().rank(QUEUE_KEY, userId);
        return rank != null ? rank + 1 : null;
    }

    /**
     * 전체 대기 인원 수 조회
     * @return 전체 대기자 수
     */
    public Long getTotalWaitingCount() {
        return redisTemplate.opsForZSet().zCard(QUEUE_KEY);
    }

    /**
     * 대기열에서 처리 가능 상태로 전환 (스케줄러 등에서 호출)
     * @param count 처리할 인원 수
     */
    public void allowEntry(int count) {
        // 가장 오래 기다린 N명 추출
        Set<String> userIds = redisTemplate.opsForZSet().range(QUEUE_KEY, 0, count - 1);
        if (userIds != null && !userIds.isEmpty()) {
            for (String userId : userIds) {
                // 처리 가능(진입 가능) 셋으로 이동
                redisTemplate.opsForSet().add(PROCEED_KEY, userId);
                // 대기열에서 제거
                redisTemplate.opsForZSet().remove(QUEUE_KEY, userId);
            }
        }
    }

    /**
     * 현재 진입 가능한 상태인지 확인
     * @param userId 사용자 ID
     * @return 진입 가능 여부
     */
    public boolean isAllowed(String userId) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(PROCEED_KEY, userId));
    }
    
    /**
     * 티켓팅 완료 후 권한 제거
     * @param userId 사용자 ID
     */
    public void removeAllowed(String userId) {
        redisTemplate.opsForSet().remove(PROCEED_KEY, userId);
    }
}
