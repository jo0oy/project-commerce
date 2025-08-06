package com.jo0oy.pointservicebatch.job;

import com.jo0oy.pointservicebatch.domain.PointBalance;
import com.jo0oy.pointservicebatch.listener.JobCompletionNotificationListener;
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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;

/**
 * 포인트 잔액 동기화 배치 Job 설정
 *
 * [주요 기능]
 * - Redis 캐시와 DB의 포인트 잔액 동기화
 */
@Slf4j
@RequiredArgsConstructor
@Configuration
public class PointBalanceSyncJobConfig {

    private final JobRepository jobRepository;
    private final EntityManagerFactory entityManagerFactory;
    private final PlatformTransactionManager transactionManager;
    private final RedisTemplate<String, String> redisTemplate;
    private final JobCompletionNotificationListener jobCompletionNotificationListener;

    // 포인트 잔액 Redis 캐시에 일괄 업데이트 동기화 Job
    @Bean
    public Job pointBalanceSyncJob() {
        return new JobBuilder("pointBalanceSyncJob", jobRepository)
            .listener(jobCompletionNotificationListener)
            .start(syncPointBalanceStep())
            .build();
    }

    @Bean
    public Step syncPointBalanceStep() {
        return new StepBuilder("syncPointBalanceStep", jobRepository)
            .<PointBalance, Map.Entry<String, Long>>chunk(1000, transactionManager)
            .reader(pointBalanceReader())
            .processor(pointBalanceProcessor())
            .writer(pointBalanceWriter())
            .build();
    }

    @Bean
    @StepScope
    public JpaPagingItemReader<PointBalance> pointBalanceReader() {
        return new JpaPagingItemReaderBuilder<PointBalance>()
            .name("pointBalanceReader")
            .entityManagerFactory(entityManagerFactory)
            .pageSize(1000)
            .queryString("SELECT pb FROM PointBalance pb")
            .build();
    }

    @Bean
    @StepScope
    public ItemProcessor<PointBalance, Map.Entry<String, Long>> pointBalanceProcessor() {
        return pointBalance -> Map.entry(
            String.format("point:balance:%d", pointBalance.getUserId()),
            pointBalance.getBalance()
        );
    }

    @Bean
    @StepScope
    public ItemWriter<Map.Entry<String, Long>> pointBalanceWriter() {
        return items -> {
            ValueOperations<String, String> opsForValue = redisTemplate.opsForValue();
            items.forEach(item ->
                opsForValue.set(item.getKey(), item.getValue().toString()));
        };
    }
}
