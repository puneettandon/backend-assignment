package com.puneet.backend.repository;

import com.puneet.backend.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    @Query("""
        SELECT a FROM Attempt a
        WHERE a.status = 'PENDING'
        AND a.expiryTime < CURRENT_TIMESTAMP
    """)
    List<Attempt> findExpiredAttempts();
}
