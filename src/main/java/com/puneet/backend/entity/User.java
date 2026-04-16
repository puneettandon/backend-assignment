package com.puneet.backend.entity;


import com.puneet.backend.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "users",
        uniqueConstraints = @UniqueConstraint(columnNames = {"aadhar", "lotteryId"})
)
@Setter
@Getter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false)
    private String aadhar;

    private String name;
    private String mobile;
    private String email;

    private Long lotteryId;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    private LocalDateTime createdAt = LocalDateTime.now();

}