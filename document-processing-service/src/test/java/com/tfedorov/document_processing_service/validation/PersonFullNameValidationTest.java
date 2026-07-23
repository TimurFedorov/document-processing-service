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
public class PersonFullNameValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<Document>> errors;
	
	Document document = TestDataFactory.getValidDocument();
	
	@Test
	public void doNullTest() {
		document.setFullName(null);
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doEmptyTest() {
		document.setFullName("");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doRussianNameValidTest() {
		document.setFullName("Иванов Иван Иванович");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}

	@Test
	public void doFourNameValidTest() {
		document.setFullName("Иванов Иван Иванович Оглы");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
		
		document.setFullName("Куулар Ендан Орлан Оглу");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doComplexFamilyValidTest() {
		document.setFullName("Иванов-Петров Иван Иванович");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	
	@Test
	public void doYufamilyValidTest() {
		document.setFullName("Ю Валерия Андреевна");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}
	
	@Test
	public void doNonBreakingSpaceValidTest() {
		document.setFullName("Мустакимова Алина Фаритовна");
		errors = validator.validate(document);
		Assertions.assertTrue(errors.isEmpty());
	}

	@Test
	public void doManySpacesInvalidTest() {
		document.setFullName("Ворожбитов	Иван	Сергеевич");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
		System.out.println(errors);
	}
	
	@Test
	public void doNewLineInvalidTest() {
		document.setFullName("Мустакимова Алина Фаритовна\r\n");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
	
	@Test
	public void doBorderSpaceInvalidTest() {
		document.setFullName(" Иванов Иван Иванович ");
		errors = validator.validate(document);
		Assertions.assertFalse(errors.isEmpty());
	}
}
