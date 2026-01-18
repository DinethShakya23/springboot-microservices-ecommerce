package com.ecommerce.catalogservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupListener {

    private static final Logger logger = LoggerFactory.getLogger(StartupListener.class);

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("========================================");
        logger.info("Catalog Service is UP and RUNNING!");
        logger.info("========================================");
        logger.info("Server is listening on: http://localhost:8081");
        logger.info("Swagger UI: http://localhost:8081/swagger-ui.html");
        logger.info("Actuator: http://localhost:8081/actuator");
        logger.info("========================================");
    }
}
