package com.example.data_quality.dto.txt;

public record ValidationError(
        String code,
        String message,
        Integer line,
        String field
) {

}

