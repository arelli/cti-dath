package org.ctidath.app.service;

import org.ctidath.app.config.RabbitMqConfig;
import org.ctidath.app.dto.WebsiteInfo;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebsiteRmqPublisher {

    private final RabbitTemplate rabbitTemplate;

    public WebsiteRmqPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(WebsiteInfo websiteInfo) {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.WEBSITE_QUEUE,
                websiteInfo
        );
    }
}