package com.ahn.ticketing.web.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 티켓 예약 요청 DTO
 */
@Getter
@Setter
public class ReservationRequest {
    private String userId;
    private Long concertId;
    private Long scheduleId;
    private Long seatId;
}
