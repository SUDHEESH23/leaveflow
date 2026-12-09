package com.example.leaveflow.event;

import com.example.leaveflow.event.LeaveApprovedEvent;
import com.example.leaveflow.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LeaveNotificationListener{

    private final NotificationService notificationService;

    public LeaveNotificationListener(
            NotificationService notificationService
    ){
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLeaveApproved(LeaveApprovedEvent event){
        notificationService.sendApprovalEmailAsync(event.employeeEmail());
    }
}