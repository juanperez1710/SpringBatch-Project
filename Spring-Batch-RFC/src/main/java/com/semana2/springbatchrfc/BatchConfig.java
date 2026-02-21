package com.semana2.springbatchrfc;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.*;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.*;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing

public class BatchConfig {

    @Bean
    public RfcProcessor processor() {
        return new RfcProcessor();
    }


    @Bean
    public FlatFileItemReader<Personaje> reader() {
        FlatFileItemReader<Personaje> reader = new FlatFileItemReader<>();
        reader.setResource(new ClassPathResource("personajes.csv"));
        reader.setLinesToSkip(1);

        DefaultLineMapper<Personaje> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setNames("nombre", "apellido", "lugarNacimiento", "fechaNacimiento");

        BeanWrapperFieldSetMapper<Personaje> mapper = new BeanWrapperFieldSetMapper<>();
        mapper.setTargetType(Personaje.class);

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(mapper);

        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public JdbcBatchItemWriter<Personaje> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Personaje>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO personaje (nombre, apellido, lugarNacimiento, fechaNacimiento, rfc) "
                        + "VALUES (:nombre, :apellido, :lugarNacimiento, :fechaNacimiento, :rfc)")
                .dataSource(dataSource)
                .build();
    }



    @Bean
    public Job generarRfcJob(JobRepository jobRepository, Step generarRfcStep) {
        return new JobBuilder("GenerarRFCJob", jobRepository)
                .start(generarRfcStep)
                .build();
    }

    @Bean
    public Step generarRfcStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               FlatFileItemReader<Personaje> reader,
                               RfcProcessor processor,
                              JdbcBatchItemWriter<Personaje> writer) {
        return new StepBuilder("GenerarRFCStep", jobRepository)
                .<Personaje, Personaje>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

}
