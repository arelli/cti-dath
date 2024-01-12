package org.ctidath.app.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String WEBSITE_QUEUE = "website.crawl.results";

    @Bean
    public Queue websiteQueue() {
        return new Queue(WEBSITE_QUEUE, true);
    }
}