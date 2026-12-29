package com.example.leaveflow.event;

import java.time.LocalDate;

public record LeaveApprovedEvent(
        Integer leaveRequestId,
        String employeeEmail,
        LocalDate startDate,
        LocalDate endDate
) {}