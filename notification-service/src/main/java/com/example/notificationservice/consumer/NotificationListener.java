package com.example.notificationservice.consumer;

import com.example.notificationservice.event.LeaveApprovedEvent;
import com.example.notificationservice.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationListener {

    private final EmailService emailService;

    public NotificationListener(EmailService emailService){
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${kafka.topic}")
    public void onReceivedNotification(LeaveApprovedEvent leaveApprovedEvent){
        log.info("Event arrived at onReceivedNotification method for leave request id {}", leaveApprovedEvent.leaveRequestId());
        emailService.send(leaveApprovedEvent);
    }
}
