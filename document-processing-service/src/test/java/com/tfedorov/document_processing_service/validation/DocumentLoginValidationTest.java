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
public class DocumentLoginValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> errors;
	
	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setLogin(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doEmptyTest() {
		document.setLogin("");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNumberValidTest() {
		document.setLogin("123456");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doUnderscoreSymbolValidTest() {
		document.setLogin("ab_34");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doHyphenSymbolValidTest() {
		document.setLogin("ab-34");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doSpacedNumberInvalidTest() {
		document.setLogin("12  3456");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doNotEnoughSymbolsInvalidTest() {
		document.setLogin("1");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doTooManySymbolsInvalidTest() {
		document.setLogin("a".repeat(31));
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
}
