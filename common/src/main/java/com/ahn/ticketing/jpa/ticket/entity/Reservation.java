package com.ahn.ticketing.jpa.ticket.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 티켓 예약 정보 테이블
 * 사용자가 선택한 좌석에 대한 예약 상태와 만료 시간을 관리합니다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "reservation")
@EntityListeners(AuditingEntityListener.class)
public class Reservation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @Column(nullable = false)
    private Long userId; // 예약자 ID (MSA 환경을 고려하여 ID만 관리)

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    private Seat seat; // 예약된 좌석 정보

    @Enumerated(EnumType.STRING)
    private ReservationStatus status; // 예약 현재 상태 (PENDING, PAID, CANCELLED)

    @CreatedDate
    private LocalDateTime reservationTime; // 예약 신청 시간

    @Column(nullable = false)
    private LocalDateTime expireAt; // 결제 제한 시간 (이 시간까지 미결제 시 자동 취소)

    public enum ReservationStatus {
        PENDING,  // 결제 대기 중
        PAID,     // 결제 및 확정 완료
        CANCELLED // 시간 초과 혹은 수동 취소
    }

    // 생성자 메서드
    public static Reservation createReservation(Long userId, Seat seat) {
        Reservation reservation = new Reservation();
        reservation.userId = userId;
        reservation.seat = seat;
        reservation.status = ReservationStatus.PENDING;
        reservation.expireAt = LocalDateTime.now().plusMinutes(5); // 5분 내 미결제 시 취소
        return reservation;
    }
}