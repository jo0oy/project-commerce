package com.jo0oy.pointservice.domain;

import com.jo0oy.pointservice.exception.InsufficientPointBalanceException;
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
@Table(name = "point_balance")
public class PointBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long balance = 0L;

    @Version
    private Long version = 0L;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public PointBalance(Long userId, Long balance) {
        this.userId = userId;
        this.balance = balance != null ? balance : 0L;
        this.version = 0L;
    }

    public void addBalance(Long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (this.balance == null) {
            this.balance = 0L;
        }

        this.balance += amount;
    }

    public void subtractBalance(Long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (this.balance == null) {
            this.balance = 0L;
        }

        if(this.balance < amount) {
            throw new InsufficientPointBalanceException();
        }

        this.balance -= amount;
    }

    public void setBalance(Long balance) {
        if(balance == null || this.balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative or null");
        }

        this.balance = balance;
    }
}
