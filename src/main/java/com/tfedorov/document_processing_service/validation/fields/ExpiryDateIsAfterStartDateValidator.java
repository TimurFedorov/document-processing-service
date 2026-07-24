package com.tfedorov.document_processing_service.validation.fields;

import com.tfedorov.document_processing_service.model.Document;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ExpiryDateIsAfterStartDateValidator implements ConstraintValidator<ExpiryDateIsAfterStartDate, Document> {

	public void initialize(ExpiryDateIsAfterStartDate constraintAnnotation) {
	}

	@Override
	public boolean isValid(Document doc, ConstraintValidatorContext context) {
		return doc == null || doc.getStartDate() == null || doc.getExpiryDate() == null
				|| doc.getExpiryDate().isAfter(doc.getStartDate());
	}

}
