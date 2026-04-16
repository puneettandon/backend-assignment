package com.puneet.backend.entity;

import com.puneet.backend.enums.AttemptStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "attempts")
@Data
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attemptId;

    private Long userId;
    private Long lotteryId;

    @Enumerated(EnumType.STRING)
    private AttemptStatus status;

    private LocalDateTime expiryTime;


}