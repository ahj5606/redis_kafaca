package com.ahn.ticketing.jpa.ticket.repository;

import com.ahn.ticketing.jpa.ticket.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ConcertRepository extends JpaRepository<Concert, Long> {

    /**
     * 가장 최근의 혹은 활성화된 콘서트의 동시 접속 허용 수를 가져옴
     * (실제 운영 환경에서는 특정 콘서트 ID 기반으로 조회하거나, 
     *  Global Configuration 테이블을 별도로 두는 것이 일반적입니다.)
     */
    @Query("SELECT c.maxConcurrentUsers FROM Concert c WHERE c.id = (SELECT MAX(c2.id) FROM Concert c2)")
    Optional<Integer> findLatestMaxConcurrentUsers();
}
