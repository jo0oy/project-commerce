package com.jo0oy.pointservice.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "point")
public class Point {

    public enum PointType {
        EARNED,       // 적립
        USE,        // 사용
        CANCEL      // 취소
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

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Long balanceSnapshot;

    @Version
    private Long version = 0L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "point_balance_id")
    private PointBalance pointBalance;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public Point(Long userId,
                 Long amount,
                 PointType type,
                 String description,
                 Long balanceSnapshot,
                 PointBalance pointBalance
    ) {
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.balanceSnapshot = balanceSnapshot;
        this.pointBalance = pointBalance;
        this.version = 0L;
    }
}
