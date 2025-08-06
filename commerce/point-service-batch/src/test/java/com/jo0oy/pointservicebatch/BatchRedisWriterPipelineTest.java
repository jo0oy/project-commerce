package com.jo0oy.pointservicebatch;

import com.jo0oy.pointservicebatch.repository.PointBalanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

@ActiveProfiles("test")
@SpringBootTest
public class BatchRedisWriterPipelineTest {

    @Autowired
    private PointBalanceRepository pointBalanceRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private Chunk<Map.Entry<String, Long>> chunk = null;

    @BeforeEach
    void initData() {
        List<Map.Entry<String, Long>> items = pointBalanceRepository.findAll()
            .stream().map(pointBalance -> Map.entry(
                    String.format("point:balance:%d", pointBalance.getUserId()),
                    pointBalance.getBalance()
                )
            ).toList();

        chunk = new Chunk<>(items);
    }

    @Test
    public void redis_simple_write_test() throws Exception {
        ItemWriter<Map.Entry<String, Long>> itemWriter = items -> {
            ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
            items.forEach(
                item -> valueOperations.set(item.getKey(), item.getValue().toString())
            );
        };


        long start = System.currentTimeMillis();
        itemWriter.write(chunk);
        long end = System.currentTimeMillis();

        long totalTime = end - start;
        System.out.println("totalTime = " + totalTime + "ms\n");
    }

    @Test
    public void redis_pipeline_write_test() throws Exception {
        ItemWriter<Map.Entry<String, Long>> itemWriter = items -> redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            StringRedisConnection stringRedisConnection = (StringRedisConnection) connection;
            items.forEach(item -> {
                stringRedisConnection.set(item.getKey(), item.getValue().toString());
            });

            return null;
        });


        long start = System.currentTimeMillis();
        itemWriter.write(chunk);
        long end = System.currentTimeMillis();

        long totalTime = end - start;
        System.out.println("totalTime = " + totalTime + "ms\n");
    }
}
