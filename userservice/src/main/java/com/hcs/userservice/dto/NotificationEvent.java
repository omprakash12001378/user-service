package com.hcs.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent implements Serializable {
    private UUID userId;
    private String eventType;
    private String recipientEmail;
    private String recipientName;
    private String subject;
    private String templateName;
    private Map<String, Object> data;
    private LocalDateTime timestamp;
}

