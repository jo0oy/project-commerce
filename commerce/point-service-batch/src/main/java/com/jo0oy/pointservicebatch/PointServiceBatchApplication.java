package com.jo0oy.pointservicebatch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class PointServiceBatchApplication {

    private final JobLauncher jobLauncher;
    private final Job pointBalanceSyncJob;
    private final Job generateDailyPointReportJob;
    private static final String JOB_NAME_OPTION = "job.name";

    public PointServiceBatchApplication(JobLauncher jobLauncher,
                                        Job pointBalanceSyncJob,
                                        Job generateDailyPointReportJob) {
        this.jobLauncher = jobLauncher;
        this.pointBalanceSyncJob = pointBalanceSyncJob;
        this.generateDailyPointReportJob = generateDailyPointReportJob;
    }

    public static void main(String[] args) {
        SpringApplication.run(PointServiceBatchApplication.class, args);
    }

    @Bean
    public ApplicationRunner runner() {
        return args -> {
            if (args.containsOption(JOB_NAME_OPTION)) {
                List<String> jobNames = args.getOptionValues(JOB_NAME_OPTION);

                for (String jobName : jobNames) {
                    switch (jobName) {
                        case "pointBalanceSyncJob":
                            jobLauncher.run(
                                pointBalanceSyncJob,
                                new JobParametersBuilder()
                                    .addLong("timestamp", System.currentTimeMillis())
                                    .toJobParameters()
                            );
                            break;
                        case "generateDailyPointReportJob":
                            jobLauncher.run(
                                generateDailyPointReportJob,
                                new JobParametersBuilder()
                                    .addLong("timestamp", System.currentTimeMillis())
                                    .toJobParameters()
                            );
                            break;
                    }
                }
            }
        };
    }
}
