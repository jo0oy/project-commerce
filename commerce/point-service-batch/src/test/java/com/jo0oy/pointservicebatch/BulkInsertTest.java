package com.jo0oy.pointservicebatch;

import com.jo0oy.pointservicebatch.domain.DailyPointReport;
import com.jo0oy.pointservicebatch.repository.DailyPointReportJdbcRepository;
import com.jo0oy.pointservicebatch.repository.DailyPointReportRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class BulkInsertTest {

    @Autowired
    private DailyPointReportJdbcRepository dailyPointReportJdbcRepository;

    @Autowired
    private DailyPointReportRepository dailyPointReportRepository;

    @Test
    public void bulkInsert() {
        List<DailyPointReport> dailyPointReports = new ArrayList<>();

        for (int i = 1; i <= 15; i++) {
            dailyPointReports.add(
                new DailyPointReport(
                    (long) i,
                    LocalDate.now(),
                    (long) i * 10,
                    (long) i * 15,
                    (long) i * 3,
                    null
                )
            );
        }

        dailyPointReportJdbcRepository.saveAll(dailyPointReports);

        List<DailyPointReport> result = dailyPointReportRepository.findAll();

        assertThat(result).hasSize(15);
        DailyPointReport report = result.get(3);
        assertThat(report).isNotNull();
        assertThat(report.getId()).isEqualTo(4);
    }

    @AfterEach
    public void afterEach() {
        dailyPointReportRepository.deleteAll();
    }
}
