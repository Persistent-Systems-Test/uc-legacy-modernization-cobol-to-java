package com.carddemo.service;

import com.carddemo.model.dto.ReportRequest;
import com.carddemo.model.dto.ReportResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Replaces CORPT00C.CBL — Report submission (649 lines).
 *
 * <p>Original COBOL flow:
 * <ol>
 *   <li>User enters report name, start date (YYYY-MM-DD), end date (YYYY-MM-DD)</li>
 *   <li>Validate dates via LINK CSUTLDTC (date utility subroutine):
 *     <ul>
 *       <li>Check format matches 'YYYY-MM-DD'</li>
 *       <li>Validate month (01-12), day (01-31), year (reasonable range)</li>
 *       <li>CSUTLDTC-RESULT-SEV-CD of '0000' = valid</li>
 *     </ul>
 *   </li>
 *   <li>Validate end date >= start date</li>
 *   <li>Construct JCL job card lines (JOB-DATA):
 *     <pre>
 *     //TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,
 *     // NOTIFY=&amp;SYSUID
 *     //JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')
 *     //STEP10 EXEC PROC=TRANREPT
 *     </pre>
 *   </li>
 *   <li>WRITEQ TD QUEUE('JOBS') for each JCL line — submits batch job
 *       via extra-partition TDQ to internal reader</li>
 *   <li>Display "Report submitted" confirmation</li>
 * </ol>
 *
 * <p>Modernized: validates dates, generates a job tracking ID (replaces
 * JCL submission), and returns accepted status. Actual report generation
 * would be handled by an async job processor (e.g., Spring Batch).
 */
@Service
public class ReportService {

    public ReportResponse generateReport(ReportRequest request) {
        LocalDate startDate = parseAndValidateDate(request.startDate(), "Start date");
        LocalDate endDate = parseAndValidateDate(request.endDate(), "End date");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }

        String jobId = UUID.randomUUID().toString();

        return new ReportResponse(
                jobId,
                request.reportName().trim(),
                request.startDate(),
                request.endDate(),
                "ACCEPTED",
                LocalDateTime.now()
        );
    }

    private LocalDate parseAndValidateDate(String dateStr, String fieldName) {
        if (dateStr == null || dateStr.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        if (!dateStr.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException(
                    fieldName + " must be in YYYY-MM-DD format: " + dateStr);
        }
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    fieldName + " is not a valid date: " + dateStr);
        }
    }
}
