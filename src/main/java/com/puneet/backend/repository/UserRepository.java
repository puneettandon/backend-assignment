package com.puneet.backend.repository;


import com.puneet.backend.entity.User;
import com.puneet.backend.enums.UserStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByAadharAndLotteryId(String aadhar, Long lotteryId);

    List<User> findTop50ByLotteryIdAndStatus(Long lotteryId, UserStatus status);

    @Query("""
    SELECT MIN(u.userId), MAX(u.userId)
    FROM User u
    WHERE u.lotteryId = :lotteryId
    AND u.status = 'REGISTERED'
""")
    Object[] findMinMaxUserId(Long lotteryId);

    @Query("""
    SELECT u FROM User u
    WHERE u.lotteryId = :lotteryId
    AND u.status = 'REGISTERED'
    AND u.userId >= :randomId
    ORDER BY u.userId ASC
""")
    List<User> findRandomUsers(Long lotteryId, Long randomId, Pageable pageable);

    long countByLotteryIdAndStatus(Long lotteryId, UserStatus status);

}