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
public class PersonPassportNumberValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> errors;
	
	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setPassportNumber(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doEmptyTest() {
		document.setPassportNumber("");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNumberValidTest() {
		document.setPassportNumber("123456");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doLetterNumberInvalidTest() {
		document.setPassportNumber("ABC123");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doSpacedNumberInvalidTest() {
		document.setPassportNumber("12 3456");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNotEnoughDigitsInvalidTest() {
		document.setPassportNumber("12");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doTooManyDigitsInvalidTest() {
		document.setPassportNumber("1234567");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
}
