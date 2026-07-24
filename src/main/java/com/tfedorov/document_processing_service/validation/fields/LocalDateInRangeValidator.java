package com.tfedorov.document_processing_service.validation.fields;

import java.time.LocalDate;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LocalDateInRangeValidator implements ConstraintValidator<LocalDateInRange, LocalDate> {

	private int minAge;

    private int maxAge;

    public void initialize(LocalDateInRange localDateInRange) {
        this.minAge = localDateInRange.minAge();
        this.maxAge = localDateInRange.maxAge();
    }

	@Override
	public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
		return value == null ||
				(value.isBefore(LocalDate.now().minusYears(minAge)) &&
				 value.isAfter(LocalDate.now().minusYears(maxAge)));
	}
}
