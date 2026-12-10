package com.puce.resourceloop.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Activa la auditoría de fechas de JPA. */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
