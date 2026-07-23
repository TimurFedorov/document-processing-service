package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Document;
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
public class PersonBirthDateValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> errors;
	
	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setBirthDate(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doBirthDateValidTest() {
		document.setBirthDate(LocalDate.now().minusYears(21));
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doPersonBefore18AgeInvalidTest() {
		document.setBirthDate(LocalDate.now().minusYears(16));
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
		System.out.println(errors);
	}
	
	@Test
	public void doPersonAfter75AgeInvalidTest() {
		document.setBirthDate(LocalDate.now().minusYears(76));
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
		System.out.println(errors);
	}

}
