package com.financialclearing.saga.infrastructure.persistence.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
public class SagaMongoConfiguration {
}
