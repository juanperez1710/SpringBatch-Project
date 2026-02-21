package com.semana2.springbatchrfc;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringBatchRfcApplication implements CommandLineRunner {
    private final JobLauncher jobLauncher;
    private final Job generarRfcJob;

    public SpringBatchRfcApplication(JobLauncher jobLauncher, Job generarRfcJob) {
        this.jobLauncher = jobLauncher;
        this.generarRfcJob = generarRfcJob;
    }

    public static void main(String[] args) {
        SpringApplication.run(SpringBatchRfcApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis()) // parámetro único
                .toJobParameters();

        jobLauncher.run(generarRfcJob, params);
    }
}


