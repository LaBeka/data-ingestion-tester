package com.example.data_quality.dto.txt;

import java.util.List;

public record ValidationReportDto(
        String jobId,
        List<FileValidationResultDto> results
) {

}
