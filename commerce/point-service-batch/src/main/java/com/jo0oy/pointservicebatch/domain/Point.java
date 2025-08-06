package com.jo0oy.pointservicebatch.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "point")
public class Point {

    public enum PointType {
        EARNED,       // 적립
        USED,        // 사용
        CANCELLED      // 취소
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PointType type;

    private String description;

    @Column(nullable = false)
    private Long balanceSnapshot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "point_balance_id")
    private PointBalance pointBalance;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Point(Long userId,
                 Long amount,
                 PointType type,
                 Long balanceSnapshot,
                 String description,
                 PointBalance pointBalance,
                 LocalDateTime createdAt,
                 LocalDateTime updatedAt) {
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.balanceSnapshot = balanceSnapshot;
        this.description = description;
        this.pointBalance = pointBalance;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.updatedAt = updatedAt != null ? updatedAt : LocalDateTime.now();
    }
}
