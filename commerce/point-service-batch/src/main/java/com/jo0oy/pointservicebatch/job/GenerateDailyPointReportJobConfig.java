package com.jo0oy.pointservicebatch.job;

import com.jo0oy.pointservicebatch.domain.DailyPointReport;
import com.jo0oy.pointservicebatch.domain.Point;
import com.jo0oy.pointservicebatch.listener.JobCompletionNotificationListener;
import com.jo0oy.pointservicebatch.repository.DailyPointReportJdbcRepository;
import com.jo0oy.pointservicebatch.util.RedisDataExtractor;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.item.redis.RedisItemReader;
import org.springframework.batch.item.redis.builder.RedisItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 일별 포인트 변동 현황 리포트 생성 및 저장 배치 Job 설정
 *
 * [주요 기능]
 * 1. 전일 포인트 트랜잭션 기반 일별 사용자 포인트 변동 현황 누적 집계
 * 2. 누적 결과 기반 전일 포인트 변동 현황 리포트 생성 및 저장
 */
@Slf4j
@RequiredArgsConstructor
@Configuration
public class GenerateDailyPointReportJobConfig {

    private final JobRepository jobRepository;
    private final EntityManagerFactory entityManagerFactory;
    private final PlatformTransactionManager transactionManager;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JobCompletionNotificationListener jobCompletionNotificationListener;
    private final DailyPointReportJdbcRepository dailyPointReportJdbcRepository;


    // 일별 포인트 변동 현황 리포트 생성 및 저장 Job
    @Bean
    public Job generateDailyPointReportJob() {
        return new JobBuilder("generateDailyPointReportJob", jobRepository)
            .listener(jobCompletionNotificationListener)
            .start(accumulateDailyPointStep())
            .next(generateDailyPointReportStep())
            .build();
    }


    // 전일 사용자별 포인트 변동 현황 누적 집계 Step
    @Bean
    public Step accumulateDailyPointStep() {
        return new StepBuilder("accumulateDailyPointStep", jobRepository)
            .<Point, Point>chunk(1000, transactionManager)
            .reader(pointReader())
            .writer(pointSummaryWriter())
            .build();
    }

    @StepScope
    @Bean
    public JpaPagingItemReader<Point> pointReader() {
        Map<String, Object> parameters = new HashMap<>();
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        parameters.put("startTime", yesterday.withHour(0).withMinute(0).withSecond(0));
        parameters.put("endTime", yesterday.withHour(23).withMinute(59).withSecond(59));

        return new JpaPagingItemReaderBuilder<Point>()
            .name("pointReader")
            .entityManagerFactory(entityManagerFactory)
            .pageSize(1000)
            .queryString("SELECT p FROM Point p BETWEEN :startTime AND :endTime")
            .parameterValues(parameters)
            .build();
    }

    @StepScope
    @Bean
    public ItemWriter<Point> pointSummaryWriter() {
        return items -> {
            redisTemplate.executePipelined((RedisCallback<?>) connection -> {
                StringRedisConnection stringConn = (StringRedisConnection) connection;

                items.forEach(item -> {
                    String reportDate = LocalDate.now().minusDays(1).toString();
                    String targetDate = reportDate.replace("-", "");
                    String key = String.format("point:%d:%s", item.getUserId(), targetDate);

                    stringConn.hSet(key, "userId", item.getUserId().toString());
                    stringConn.hSet(key, "reportDate", reportDate);

                    String typeKey = item.getType().name().toLowerCase();
                    stringConn.hIncrBy(key, typeKey, item.getAmount());
                });

                return null;
            });
        };
    }


    // 누적 결과에 따른 일별 사용자 포인트 변동 현황 리포트 생성 및 저장 Step
    @Bean
    public Step generateDailyPointReportStep() {
        return new StepBuilder("generateDailyPointReportStep", jobRepository)
            .<Object, DailyPointReport>chunk(1000, transactionManager)
            .reader(pointReportRedisReader())
            .processor(dailyPointReportProcessor())
            .writer(dailyPointReportWriter())
            .build();
    }

    @StepScope
    @Bean
    public RedisItemReader<String, Object> pointReportRedisReader() {
        String targetDay = LocalDate.now().minusDays(1).toString().replace("-", "");
        String key = String.format("point:*:%s", targetDay);

        return new RedisItemReaderBuilder<String, Object>()
            .redisTemplate(redisTemplate)
            .scanOptions(
                ScanOptions.scanOptions()
                    .match(key)
                    .count(1000)
                    .build()
            )
            .build();
    }

    @StepScope
    @Bean
    public ItemProcessor<Object, DailyPointReport> dailyPointReportProcessor() {
        return item -> {
            Map<String, String> mapData = RedisDataExtractor.getMapData(item);

            if(mapData == null || mapData.isEmpty()){ return null; }

            return new DailyPointReport(mapData);
        };
    }

    @StepScope
    @Bean
    public ItemWriter<DailyPointReport> dailyPointReportWriter() {
        return reports -> {
            List<DailyPointReport> reportList = new ArrayList<>();
            reports.forEach(reportList::add);

            dailyPointReportJdbcRepository.saveAll(reportList);
        };
    }
}
