package com.ahn.ticketing.web.controller;

import com.ahn.ticketing.web.dto.ReservationRequest;
import com.ahn.ticketing.web.service.QueueService;
import com.ahn.ticketing.web.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 티켓팅 API 컨트롤러
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TicketingController {

    private final QueueService queueService;
    private final ReservationService reservationService;

    /**
     * 대기열 진입 API
     */
    @PostMapping("/queue/join")
    public ResponseEntity<Map<String, Object>> joinQueue(@RequestParam String userId) {
        Long rank = queueService.joinQueue(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("rank", rank);
        response.put("status", "WAITING");
        return ResponseEntity.ok(response);
    }

    /**
     * 대기열 순번 조회 API
     */
    @GetMapping("/queue/status")
    public ResponseEntity<Map<String, Object>> getQueueStatus(@RequestParam String userId) {
        Long rank = queueService.getRank(userId);
        boolean isAllowed = queueService.isAllowed(userId);
        Long totalWaiting = queueService.getTotalWaitingCount();
        
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("rank", rank);
        response.put("totalWaiting", totalWaiting);
        response.put("status", isAllowed ? "ALLOWED" : "WAITING");
        return ResponseEntity.ok(response);
    }

    /**
     * 티켓 예약 (점유) API
     */
    @PostMapping("/tickets/reserve")
    public ResponseEntity<Map<String, String>> reserve(@RequestBody ReservationRequest request) {
        String result = reservationService.reserveTicket(request);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", result);
        
        if ("SUCCESS".equals(result)) {
            // 티켓팅 성공 시 대기열 권한 만료 처리 (상황에 따라 다름)
            // queueService.removeAllowed(request.getUserId());
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(409).body(response);
        }
    }
}
