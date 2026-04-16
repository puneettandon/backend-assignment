package com.puneet.backend.entity;


import com.puneet.backend.enums.LotteryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Lottery {

    @Id
    private Long lotteryId;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private LotteryStatus status;

}
