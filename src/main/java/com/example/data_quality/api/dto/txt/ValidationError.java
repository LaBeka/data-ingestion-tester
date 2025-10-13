package com.example.data_quality.api.dto.txt;

public record ValidationError(
        String code,
        String message,
        Integer line,
        String field
) {

}

