package com.tfedorov.document_processing_service.dto;

public record Passport(
        String passportSeries,
        String passportNumber
) {
}

