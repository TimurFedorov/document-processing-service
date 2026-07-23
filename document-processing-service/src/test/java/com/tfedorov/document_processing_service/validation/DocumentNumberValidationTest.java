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
public class DocumentNumberValidationTest {

	@Autowired
	private Validator validator;

	private Set<ConstraintViolation<Document>> errors;

	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setDocNumber(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doEmptyTest() {
		document.setDocNumber("");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNumberValidTest() {
		document.setDocNumber("123456");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doUnderscoreSymbolValidTest() {
		document.setDocNumber("ab_34");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doHyphenSymbolValidTest() {
		document.setDocNumber("ab-34");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doSpacedNumberInvalidTest() {
		document.setDocNumber("12 3456");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNotEnoughSymbolsInvalidTest() {
		document.setDocNumber("1");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doTooManySymbolsInvalidTest() {
		document.setDocNumber("a".repeat(51));
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
}
