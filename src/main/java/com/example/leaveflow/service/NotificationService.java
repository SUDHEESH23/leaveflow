package com.example.leaveflow.service;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final ExecutorService pool = Executors.newFixedThreadPool(4);

    public void sendApprovalEmailAsync(String email){
        log.info("Submitting the email task for {} on thread {}", email, Thread.currentThread().getName());
        pool.submit(() -> {
            try{
                log.info("Starting the email send for {} on thread: {}", email, Thread.currentThread().getName());
                Thread.sleep(2000);
                log.info("Finished the email send for {}", email);
            }
            catch (InterruptedException e){
                Thread.currentThread().interrupt();
                log.error("Email task interrupted for {}", email, e);
            }
            catch (Exception e){
                log.error("Failed to send email to {}", email, e);
            }
        });
    }

    @PreDestroy
    public void shutdownPool() {
        pool.shutdown();
    }
}
