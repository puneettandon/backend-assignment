package com.puneet.backend.repository;


import com.puneet.backend.entity.Lottery;
import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface LotteryRepository extends JpaRepository<Lottery, Long> {

    @Query("SELECT l FROM Lottery l WHERE l.status = 'OPEN'")
    Lottery findActiveLottery();

    @Query(value = """
    SELECT lottery_id FROM lottery
    ORDER BY lottery_id DESC
    LIMIT 5
""", nativeQuery = true)
    List<Long> findLast5LotteryIds();
}

