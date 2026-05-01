package com.example.demo.controller__;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class TestLoggingController {
    private static final Logger logger = LoggerFactory.getLogger(TestLoggingController.class);

    @GetMapping("/info")
    public String info() {
        logger.info("Test INFO log at " + System.currentTimeMillis());
        return "logged info";
    }

    @GetMapping("/error1")
    public String error() {
        try {
            throw new RuntimeException("Test exception for Telegram");
        } catch (Exception ex) {
            logger.error("A test ERROR occurred", ex);
        }
        return "logged error";
    }
}
