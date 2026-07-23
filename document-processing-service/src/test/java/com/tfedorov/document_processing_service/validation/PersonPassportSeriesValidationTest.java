package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Document;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

@SpringBootTest(classes = { ValidationAutoConfiguration.class })
public class PersonPassportSeriesValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> errors;
	
	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setPassportSeries(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doEmptyTest() {
		document.setPassportSeries("");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doSeriesValidTest() {
		document.setPassportSeries("1234");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doLetterSeriesInvalidTest() {
		document.setPassportSeries("ABC1");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doSpacedSeriesInvalidTest() {
		document.setPassportSeries("12 34");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNotEnoughDigitsInvalidTest() {
		document.setPassportSeries("12");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doTooManyDigitsInvalidTest() {
		document.setPassportSeries("12345");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
}
