
package com.yurt.model;

public record NotificationRecord(
        int id,
        int leaveRequestId,
        String title,
        String message,
        boolean isRead,
        String createdAt
) {}
