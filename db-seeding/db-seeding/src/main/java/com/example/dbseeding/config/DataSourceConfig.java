package com.example.dbseeding.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * One DataSource and one JdbcTemplate per database. Inject a template by its
 * bean name, e.g. {@code @Qualifier("bookingJdbcTemplate") JdbcTemplate bookingJdbc}.
 */
@Configuration
public class DataSourceConfig {
    /**
     * The auth database's connection settings. Primary only because Spring
     * needs a default when there are several; always inject by name anyway.
     *
     * @return the settings from {@code seeder.datasource.auth.*}
     */
    @Bean
    @Primary
    @ConfigurationProperties("seeder.datasource.auth")
    public DataSourceProperties authDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The auth database. Primary for the same reason as its settings.
     *
     * @param properties the auth database's connection settings
     * @return the auth DataSource
     */
    @Bean
    @Primary
    public DataSource authDataSource(@Qualifier("authDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the auth database.
     *
     * @param dataSource the auth DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate authJdbcTemplate(@Qualifier("authDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

    /**
     * The user database's connection settings.
     *
     * @return the settings from {@code seeder.datasource.user.*}
     */
    @Bean
    @ConfigurationProperties("seeder.datasource.user")
    public DataSourceProperties userDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The user database.
     *
     * @param properties the user database's connection settings
     * @return the user DataSource
     */
    @Bean
    public DataSource userDataSource(@Qualifier("userDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the user database.
     *
     * @param dataSource the user DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate userJdbcTemplate(@Qualifier("userDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

    /**
     * The inventory database's connection settings.
     *
     * @return the settings from {@code seeder.datasource.inventory.*}
     */
    @Bean
    @ConfigurationProperties("seeder.datasource.inventory")
    public DataSourceProperties inventoryDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The inventory database.
     *
     * @param properties the inventory database's connection settings
     * @return the inventory DataSource
     */
    @Bean
    public DataSource inventoryDataSource(@Qualifier("inventoryDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the inventory database.
     *
     * @param dataSource the inventory DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate inventoryJdbcTemplate(@Qualifier("inventoryDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

    /**
     * The booking database's connection settings.
     *
     * @return the settings from {@code seeder.datasource.booking.*}
     */
    @Bean
    @ConfigurationProperties("seeder.datasource.booking")
    public DataSourceProperties bookingDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The booking database.
     *
     * @param properties the booking database's connection settings
     * @return the booking DataSource
     */
    @Bean
    public DataSource bookingDataSource(@Qualifier("bookingDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the booking database.
     *
     * @param dataSource the booking DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate bookingJdbcTemplate(@Qualifier("bookingDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

    /**
     * The payment database's connection settings.
     *
     * @return the settings from {@code seeder.datasource.payment.*}
     */
    @Bean
    @ConfigurationProperties("seeder.datasource.payment")
    public DataSourceProperties paymentDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The payment database.
     *
     * @param properties the payment database's connection settings
     * @return the payment DataSource
     */
    @Bean
    public DataSource paymentDataSource(@Qualifier("paymentDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the payment database.
     *
     * @param dataSource the payment DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate paymentJdbcTemplate(@Qualifier("paymentDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }

    /**
     * The notification database's connection settings.
     *
     * @return the settings from {@code seeder.datasource.notification.*}
     */
    @Bean
    @ConfigurationProperties("seeder.datasource.notification")
    public DataSourceProperties notificationDataSourceProperties(){
        return new DataSourceProperties();
    }

    /**
     * The notification database.
     *
     * @param properties the notification database's connection settings
     * @return the notification DataSource
     */
    @Bean
    public DataSource notificationDataSource(@Qualifier("notificationDataSourceProperties") DataSourceProperties properties){
        return properties.initializeDataSourceBuilder().build();
    }

    /**
     * Runs SQL against the notification database.
     *
     * @param dataSource the notification DataSource
     * @return the template
     */
    @Bean
    public JdbcTemplate notificationJdbcTemplate(@Qualifier("notificationDataSource") DataSource dataSource){
        return new JdbcTemplate(dataSource);
    }
}