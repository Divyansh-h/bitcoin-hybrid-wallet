package com.arcane.user.event;

import com.arcane.common.event.UserRegisteredEvent;
import com.arcane.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegisteredConsumer {

    private final UserService userService;

    @RabbitListener(queues = "user.registered.queue")
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Received user registered event: {}", event.getId());
        try {
            userService.createUserFromEvent(
                    event.getId(),
                    event.getEmail(),
                    event.getName(),
                    event.getRole()
            );
        } catch (Exception e) {
            log.error("Failed to process user registered event", e);
        }
    }
}
