package com.example.notificationservice.service;

import com.example.notificationservice.event.LeaveApprovedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    private final String username;
    private final JavaMailSender javaMailSender;

    public EmailService(JavaMailSender javaMailSender, @Value("${spring.mail.username}") String username){
        this.javaMailSender = javaMailSender;
        this.username = username;
    }

    public void send(LeaveApprovedEvent event) {
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(username);
        simpleMailMessage.setTo(event.employeeEmail());
        simpleMailMessage.setSubject("LEAVE APPROVED");
        simpleMailMessage.setText("Your leave request has been approved from "+event.startDate()+" till "+event.endDate());
        javaMailSender.send(simpleMailMessage);
        log.info("Leave approved mail sent for leave id {}", event.leaveRequestId());

    }
}
