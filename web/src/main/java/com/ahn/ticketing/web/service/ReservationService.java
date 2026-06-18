package com.ahn.ticketing.web.service;

import com.ahn.ticketing.web.dto.ReservationRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Redis와 Kafka를 이용한 티켓 예약 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final RedisTemplate<String, String> redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final QueueService queueService;
    private final ObjectMapper objectMapper;

    private static final String SEAT_KEY_PREFIX = "ticketing:seat:";
    private static final String RESERVATION_TOPIC = "ticketing.reservation";

    /**
     * 티켓 예약 (좌석 점유)
     * @param request 예약 요청 정보
     * @return 예약 성공 여부
     */
    public String reserveTicket(ReservationRequest request) {
        // 1. 대기열 통과 여부 확인
        if (!queueService.isAllowed(request.getUserId())) {
            throw new RuntimeException("대기열을 통과하지 않은 사용자입니다.");
        }

        String seatKey = SEAT_KEY_PREFIX + request.getSeatId();

        // 2. Redis를 이용한 좌석 선점 (분산 락/원자적 연산)
        // setIfAbsent는 값이 없을 때만 설정 (SETNX와 동일)
        // 5분 동안 임시 점유 (결제 대기 시간 등으로 활용 가능)
        Boolean isOccupied = redisTemplate.opsForValue().setIfAbsent(seatKey, request.getUserId(), Duration.ofMinutes(5));

        if (Boolean.TRUE.equals(isOccupied)) {
            try {
                // 3. Kafka를 통한 비동기 예약 처리 요청 (DB 반영 등)
                String message = objectMapper.writeValueAsString(request);
                kafkaTemplate.send(RESERVATION_TOPIC, message);
                
                log.info("예약 요청 성공 - 사용자: {}, 좌석: {}", request.getUserId(), request.getSeatId());
                return "SUCCESS";
            } catch (JsonProcessingException e) {
                // Kafka 전송 실패 시 Redis 점유 해제 (롤백)
                redisTemplate.delete(seatKey);
                throw new RuntimeException("예약 처리 중 오류가 발생했습니다.");
            }
        } else {
            return "ALREADY_OCCUPIED";
        }
    }
}
