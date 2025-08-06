package com.jo0oy.pointservicebatch.repository;

import com.jo0oy.pointservicebatch.domain.DailyPointReport;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class DailyPointReportJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void saveAll(List<DailyPointReport> entities) {
        String sql = "INSERT INTO daily_point_report(user_id, report_date, earned_amount, used_amount, cancelled_amount, net_amount) " +
            "VALUES (?, ?, ?, ?, ?, ?)"; 			// (1)

        int size = entities.size(); 		// (2)
        jdbcTemplate.batchUpdate(sql, entities, size, 	// (3)
            (PreparedStatement ps, DailyPointReport entity) -> {
                ps.setLong(1, entity.getUserId());
                ps.setDate(2, Date.valueOf(entity.getReportDate()));
                ps.setLong(3, entity.getEarnedAmount());
                ps.setLong(4, entity.getUsedAmount());
                ps.setLong(5, entity.getCancelledAmount());
                ps.setLong(6, entity.getNetAmount());
            }
        );
    }
}

