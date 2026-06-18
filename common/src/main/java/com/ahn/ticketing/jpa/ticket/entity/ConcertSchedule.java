package com.ahn.ticketing.jpa.ticket.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 콘서트 회차 정보 테이블
 * 동일한 공연 내에서 날짜와 시간대별로 구분되는 회차를 관리합니다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "concert_schedule")
public class ConcertSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "concert_id")
    private Concert concert; // 해당 회차가 속한 콘서트 정보

    @Column(nullable = false)
    private LocalDateTime concertDate; // 공연 시작 일시

    private int totalSeats; // 해당 회차의 총 좌석 수
    private int availableSeats; // 현재 예약 가능한 잔여 좌석 수
}