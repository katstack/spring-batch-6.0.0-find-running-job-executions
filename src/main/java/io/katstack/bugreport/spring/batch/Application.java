package io.katstack.bugreport.spring.batch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDateTime;

@SpringBootApplication
public class Application implements CommandLineRunner {

    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // First
        JobExecution first = jobOperator.start(demoJob, new JobParametersBuilder()
                .addLocalDateTime("now", LocalDateTime.now())
                .addLong("sleep-duration", 0L).toJobParameters());

        while (first.isRunning()) {
            Thread.sleep(1000L);
            first = jobRepository.getJobExecution(first.getId());
        }

        // Second
        JobExecution second = jobOperator.start(demoJob, new JobParametersBuilder()
                .addLocalDateTime("now", LocalDateTime.now())
                .addLong("sleep-duration", 10000L).toJobParameters());

        while (!second.isRunning()) {
            Thread.sleep(100L);
            second = jobRepository.getJobExecution(second.getId());
        }

        Thread.sleep(1000L);

        // Exception occurs here
        jobRepository.findRunningJobExecutions(demoJob.getName());
        throw new RuntimeException("never threw");
    }

    private final Job demoJob;
    private final JobRepository jobRepository;
    private final JobOperator jobOperator;

    public Application(@Qualifier("demoJob") Job demoJob,
                       JobRepository jobRepository,
                       JobOperator jobOperator) {
        this.demoJob = demoJob;
        this.jobRepository = jobRepository;
        this.jobOperator = jobOperator;
    }

}
