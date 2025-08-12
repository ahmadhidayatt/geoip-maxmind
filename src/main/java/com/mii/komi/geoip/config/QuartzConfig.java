package com.mii.komi.geoip.config;

import com.mii.komi.geoip.job.MaxmindSyncJob;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    @Value("${maxmind.update.cron}")
    private String cronExpression;

    @Bean
    public JobDetail maxmindJobDetail() {
        return JobBuilder.newJob(MaxmindSyncJob.class)
                .withIdentity("maxmindSyncJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger maxmindJobTrigger(JobDetail maxmindJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(maxmindJobDetail)
                .withIdentity("maxmindSyncTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }
}
