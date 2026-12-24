package my.utm.di.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/* ============================================================ */
/* 4.3 - Explicit Java Bean Configuration                       */
/* ============================================================ */

// @Configuration defines factory methods that register beans explicitly in the Spring IoC Container.
@Configuration
public class AppConfig {

    // @Bean registers external library classes like RestTemplate that cannot be annotated with @Service.
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
