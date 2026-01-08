package com.arcane.grading.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String GRADING_EXCHANGE = "grading.exchange";
    public static final String GRADING_QUEUE = "grading.queue";
    public static final String GRADING_ROUTING_KEY = "submission.grade";

    @Bean
    public TopicExchange gradingExchange() {
        return new TopicExchange(GRADING_EXCHANGE);
    }

    @Bean
    public Queue gradingQueue() {
        return QueueBuilder.durable(GRADING_QUEUE).build();
    }

    @Bean
    public Binding gradingBinding(Queue gradingQueue, TopicExchange gradingExchange) {
        return BindingBuilder.bind(gradingQueue).to(gradingExchange).with(GRADING_ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}
