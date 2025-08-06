package com.jo0oy.pointservicebatch.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "daily_point_report")
@Entity
public class DailyPointReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private LocalDate reportDate;

    private Long earnedAmount;

    private Long usedAmount;

    private Long cancelledAmount;

    private Long netAmount;

    @Builder
    public DailyPointReport(Long userId,
                            LocalDate reportDate,
                            Long earnedAmount,
                            Long usedAmount,
                            Long cancelledAmount,
                            Long netAmount) {
        this.userId = userId;
        this.reportDate = reportDate;
        this.earnedAmount = earnedAmount;
        this.usedAmount = usedAmount;
        this.cancelledAmount = cancelledAmount;
        this.netAmount = netAmount == null ? this.calculateNetAmount() : netAmount;
    }

    public DailyPointReport(Map<String, String> mapData) {
        this.userId = mapData.get("userId") != null ? Long.parseLong(mapData.get("userId")) : null;
        this.reportDate = mapData.get("reportDate") != null ? LocalDate.parse(mapData.get("reportDate")) : null;
        this.earnedAmount = mapData.get("earned") != null ? Long.parseLong(mapData.get("earned")) : 0L;
        this.usedAmount = mapData.get("used") != null ? Long.parseLong(mapData.get("used")) : 0L;
        this.cancelledAmount = mapData.get("cancelled") != null ? Long.parseLong(mapData.get("cancelled")) : 0L;
        this.netAmount = this.calculateNetAmount();
    }

    public Long calculateNetAmount() {
        return earnedAmount - usedAmount + cancelledAmount;
    }
}
