package com.example.dbseeding.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The connections to every database the seeder writes to, read from
 * {@code seeder.datasource.*} in application.properties.
 */
@ConfigurationProperties("seeder.datasource")
public record SeederDataSourceProperties(
        DbConnection auth,
        DbConnection user,
        DbConnection inventory,
        DbConnection booking,
        DbConnection payment,
        DbConnection notification
) {}