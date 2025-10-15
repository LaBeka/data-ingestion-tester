package com.example.data_quality.dto.txt;

import java.util.List;

public record FileValidationResultDto(
        String fileName,
        boolean success,
        String message,
        List<ValidationError> errors
) {

}

