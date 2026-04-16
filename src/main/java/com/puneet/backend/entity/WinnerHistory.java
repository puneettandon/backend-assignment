package com.puneet.backend.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "winner_history")
@Data
public class WinnerHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String aadhar;

    private Long lotteryId;

    private LocalDateTime createdAt = LocalDateTime.now();

}