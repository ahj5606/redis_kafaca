package com.ahn.ticketing.jpa.ticket.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 콘서트 기본 정보 테이블
 * 대규모 티켓팅 대상이 되는 공연의 마스터 정보를 관리합니다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "concert")
public class Concert {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "concert_id")
    private Long id;

    @Column(nullable = false)
    private String title; // 공연 제목

    private String description; // 공연 설명

    /**
     * 동시 접속 가능 인원 수 (대기열에서 한 번에 통과시킬 기준)
     * 이 설정값을 기반으로 스케줄러가 대기열 진입 인원을 조절합니다.
     */
    @Column(nullable = false)
    private Integer maxConcurrentUsers = 100;

    @OneToMany(mappedBy = "concert", cascade = CascadeType.ALL)
    private List<ConcertSchedule> schedules = new ArrayList<>();
}