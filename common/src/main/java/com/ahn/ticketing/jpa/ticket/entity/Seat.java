package com.ahn.ticketing.jpa.ticket.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 공연 좌석 정보 테이블
 * 각 회차별 좌석의 위치, 가격 및 현재 예약 상태를 관리합니다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "seat",
        indexes = {
                @Index(name = "idx_schedule_status", columnList = "schedule_id, status") // 특정 회차의 예약 가능 좌석 조회 최적화
        }
)
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seat_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ConcertSchedule schedule; // 해당 좌석이 속한 공연 회차

    @Column(nullable = false)
    private String seatNo; // 좌석 번호 (예: "A-1", "VIP-10")

    @Column(nullable = false)
    private BigDecimal price; // 좌석 가격

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status; // 좌석 상태 (AVAILABLE, TEMPORARY_RESERVED, SOLD)

    @Version
    private Long version; // DB 레벨의 낙관적 락을 위한 버전 관리

    public enum SeatStatus {
        AVAILABLE,          // 예약 가능 상태
        TEMPORARY_RESERVED, // 결제 대기 중 (Redis 선점 상태)
        SOLD                // 최종 판매 완료
    }

    // 비즈니스 로직: 좌석 선점
    public void occupy() {
        if (this.status != SeatStatus.AVAILABLE) {
            throw new IllegalStateException("이미 선택된 좌석입니다.");
        }
        this.status = SeatStatus.TEMPORARY_RESERVED;
    }

    // 비즈니스 로직: 결제 완료 확정
    public void confirm() {
        this.status = SeatStatus.SOLD;
    }
}