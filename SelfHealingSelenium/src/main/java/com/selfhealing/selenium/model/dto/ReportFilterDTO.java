package com.selfhealing.selenium.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportFilterDTO {
    private Long runId;
    private String status;
    private String format; // HTML, PDF, EXCEL
}
