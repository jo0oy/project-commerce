package com.jo0oy.pointservicebatch;

import com.jo0oy.pointservicebatch.domain.DailyPointReport;
import com.jo0oy.pointservicebatch.repository.DailyPointReportJdbcRepository;
import com.jo0oy.pointservicebatch.repository.DailyPointReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@ActiveProfiles("test")
@SpringBootTest
public class BatchWriterBulkInsertTest {

    @Autowired
    private DailyPointReportRepository dailyPointReportRepository;

    @Autowired
    private DailyPointReportJdbcRepository dailyPointReportJdbcRepository;

    private Chunk<DailyPointReport> chunk;

    @BeforeEach
    public void init() {
        List<DailyPointReport> dataList = new ArrayList<>();
        Random random = new Random();

        for (int i = 1; i <= 10000; i++) {
            dataList.add(
                DailyPointReport.builder()
                    .userId((long) i)
                    .reportDate(LocalDate.now())
                    .earnedAmount((long) (random.nextInt(10000) + 1))
                    .usedAmount((long) random.nextInt(90000))
                    .cancelledAmount((long) random.nextInt(5000))
                    .build()
            );
        }

        chunk = new Chunk<>(dataList);
    }

    @Test
    void writer_insert_single_data() throws Exception {
        ItemWriter<DailyPointReport> writer = items -> {
            List<DailyPointReport> reportList = new ArrayList<>();
            items.forEach(reportList::add);

            dailyPointReportRepository.saveAll(reportList);
        };

        long start = System.currentTimeMillis();
        writer.write(chunk);
        long end = System.currentTimeMillis();

        long totalTime = end - start;
        System.out.println("totalTime = " + totalTime + "ms\n");
    }

    @Test
    void writer_bulk_insert_data() throws Exception {
        ItemWriter<DailyPointReport> writer = items -> {
            List<DailyPointReport> reportList = new ArrayList<>();
            items.forEach(reportList::add);

            dailyPointReportJdbcRepository.saveAll(reportList);
        };

        long start = System.currentTimeMillis();
        writer.write(chunk);
        long end = System.currentTimeMillis();

        long totalTime = end - start;
        System.out.println("totalTime = " + totalTime + "ms\n");
    }
}
