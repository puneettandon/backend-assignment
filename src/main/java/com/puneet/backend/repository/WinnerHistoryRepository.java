package com.puneet.backend.repository;

import com.puneet.backend.entity.WinnerHistory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WinnerHistoryRepository extends JpaRepository<WinnerHistory, Long> {

    @Query("""
    SELECT COUNT(w) > 0 FROM WinnerHistory w
    WHERE w.aadhar = :aadhar
    AND w.lotteryId IN :lotteryIds
""")
    boolean existsInLast5Lotteries(@Param("aadhar") String aadhar,
                                   @Param("lotteryIds") List<Long> lotteryIds);
}