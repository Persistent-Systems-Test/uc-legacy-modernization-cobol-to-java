package com.carddemo.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportRequest(
        @NotBlank @Size(max = 10) String reportName,
        @NotNull String startDate,
        @NotNull String endDate
) {
}
