package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Set;

@SpringBootTest(classes = { ValidationAutoConfiguration.class })
public class DocumentDateValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> docErrors;
	private Set<ConstraintViolation<ActivationRegistryRow>> rowErrors;

	Document document = TestDataFactory.getValidDocument();
	
	private ActivationRegistryRow row = new ActivationRegistryRow(document);
	
	@Test
	public void doNullStartDateTest() {
		document.setStartDate(null);
		document.setExpiryDate(LocalDate.now());
		docErrors = validator.validate(document);
		Assertions.assertFalse(docErrors.isEmpty());
	}
	
	@Test
	public void doNullExpiryDateTest() {
		document.setStartDate(LocalDate.now());
		document.setExpiryDate(null);
		docErrors = validator.validate(document);
		Assertions.assertFalse(docErrors.isEmpty());
	}
	
	@Test
	public void doExpiryDateBeforeStartDateInvalidTest() {
		document.setStartDate(LocalDate.now());
		document.setExpiryDate(LocalDate.now().minusWeeks(2));
		rowErrors = validator.validate(row);
		Assertions.assertFalse(rowErrors.isEmpty());
	}
	
	@Test
	public void doExpiryDateAfterStartDateValidTest() {
		document.setStartDate(LocalDate.now());
		document.setExpiryDate(LocalDate.now().plusWeeks(2));
		rowErrors = validator.validate(row);
		Assertions.assertTrue(rowErrors.isEmpty());
	}
}
