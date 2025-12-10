package io.katstack.bugreport.spring.batch;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.support.JdbcDefaultBatchConfiguration;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;

import java.util.concurrent.Executors;

@Configuration
public class BatchConfig extends JdbcDefaultBatchConfiguration {
    @Override
    protected TaskExecutor getTaskExecutor() {
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }

    @Bean
    Job demoJob(JobRepository jobRepository) {
        return new JobBuilder("demoJob", jobRepository)
                .start(step1(jobRepository)).build();
    }

    @Bean
    Step step1(JobRepository jobRepository) {
        return new StepBuilder("step1", jobRepository)
                .tasklet(new MyTasklet())
                .build();
    }

    private static class MyTasklet implements Tasklet, StepExecutionListener {

        private long duration = 0L;

        @Override
        public void beforeStep(StepExecution stepExecution) {
            this.duration = stepExecution.getJobParameters().getLong("sleep-duration", 0L);
        }

        @Override
        public @Nullable RepeatStatus execute(StepContribution stepContribution, ChunkContext chunkContext) throws Exception {
            System.out.println("Hello World!");
            Thread.sleep(duration);
            return RepeatStatus.FINISHED;
        }
    }
}
