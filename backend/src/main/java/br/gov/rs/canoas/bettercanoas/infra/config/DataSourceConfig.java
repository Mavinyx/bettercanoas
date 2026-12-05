package br.gov.rs.canoas.bettercanoas.infra.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Adapts {@link DataSourceProperties} to accept libpq/Neon/Heroku {@code DATABASE_URL}
 * connection strings in addition to standard {@code JDBC_DATABASE_URL} or separated credentials.
 */
@Configuration
public class DataSourceConfig {

    @Bean
    static BeanPostProcessor neonDataSourcePropertiesPostProcessor(Environment environment) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName)
                    throws BeansException {
                if (bean instanceof DataSourceProperties properties) {
                    configureFromEnvironment(properties, environment);
                }
                return bean;
            }
        };
    }

    static void configureFromEnvironment(DataSourceProperties properties, Environment environment) {
        String jdbcUrl = stripQuotes(environment.getProperty("JDBC_DATABASE_URL"));
        if (hasText(jdbcUrl)) {
            properties.setUrl(jdbcUrl);
            return;
        }

        String databaseUrl = stripQuotes(environment.getProperty("DATABASE_URL"));
        if (hasText(databaseUrl)) {
            applyDatabaseUrl(properties, databaseUrl, environment);
        }
    }

    static void applyDatabaseUrl(
            DataSourceProperties properties, String rawUrl, Environment environment) {
        String trimmed = stripQuotes(rawUrl);
        if (!hasText(trimmed)) {
            return;
        }
        if (trimmed.startsWith("jdbc:")) {
            properties.setUrl(trimmed);
            return;
        }
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            properties.setUrl("jdbc:" + trimmed);
            return;
        }

        URI uri = URI.create(trimmed);
        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://");
        if (uri.getHost() != null) {
            jdbcUrl.append(uri.getHost());
        }
        if (uri.getPort() != -1) {
            jdbcUrl.append(':').append(uri.getPort());
        }
        if (uri.getRawPath() != null) {
            jdbcUrl.append(uri.getRawPath());
        }
        if (uri.getRawQuery() != null) {
            jdbcUrl.append('?').append(uri.getRawQuery());
        }
        properties.setUrl(jdbcUrl.toString());

        String rawUserInfo = uri.getRawUserInfo();
        if (hasText(rawUserInfo)) {
            String[] parts = rawUserInfo.split(":", 2);
            if (!hasText(environment.getProperty("DATABASE_USERNAME")) && parts.length >= 1) {
                properties.setUsername(URLDecoder.decode(parts[0], StandardCharsets.UTF_8));
            }
            if (!hasText(environment.getProperty("DATABASE_PASSWORD")) && parts.length == 2) {
                properties.setPassword(URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
    }

    private static String stripQuotes(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 2
                && ((trimmed.startsWith("\"") && trimmed.endsWith("\""))
                        || (trimmed.startsWith("'") && trimmed.endsWith("'")))) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
