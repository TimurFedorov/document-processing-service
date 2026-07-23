package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.DocumentHistory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

@SpringBootTest(classes = { ValidationAutoConfiguration.class })
public class DocumentHistoryValidationTest {

	@Autowired
	private Validator validator;
	
	private Set<ConstraintViolation<DocumentHistory>> errors;
	
	@Test
	public void doNullTest() {
		DocumentHistory history = new DocumentHistory(null, null, null, null, null);
		errors = validator.validate(history);
		Assertions.assertFalse(errors.isEmpty());
		Assertions.assertEquals(4, errors.size());
	}
}
