package com.example.leaveflow.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LeaveNotificationListener{

    private final String kafkaTopic;

    private static final Logger log = LoggerFactory.getLogger(LeaveNotificationListener.class);
    private final KafkaTemplate<String, LeaveApprovedEvent> kafkaTemplate;

    public LeaveNotificationListener(KafkaTemplate<String, LeaveApprovedEvent> kafkaTemplate, @Value("${kafka.topic}") String kafkaTopic){
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopic = kafkaTopic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLeaveApproved(LeaveApprovedEvent event){
        kafkaTemplate.send(kafkaTopic, event.employeeEmail(),event).whenComplete(
                (result, ex) -> {
                    if(ex != null){
                        log.error("Failed to publish event on kafka for employee {}", event.employeeEmail(),ex);
                    }
                    else {
                        log.info("Successfully published event with partition {} and offset {}", result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
        }
        );
    }
}