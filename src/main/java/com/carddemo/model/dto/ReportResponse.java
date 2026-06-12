package com.carddemo.model.dto;

import java.time.LocalDateTime;

public record ReportResponse(
        String jobId,
        String reportName,
        String startDate,
        String endDate,
        String status,
        LocalDateTime submittedAt
) {
}
