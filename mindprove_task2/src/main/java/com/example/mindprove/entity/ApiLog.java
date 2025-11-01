package com.example.mindprove.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String endpoint;
    private String httpMethod;

    @Column(columnDefinition = "TEXT")
    private String requestBody;

    private int responseStatus;
    private long executionTime;
    private LocalDateTime timestamp;
}

