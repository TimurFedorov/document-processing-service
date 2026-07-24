package com.tfedorov.document_processing_service.validation;

import java.time.LocalDate;

import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActivationRowFieldValueValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import jakarta.validation.Validation;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;

@TestInstance(Lifecycle.PER_CLASS)
public class MassActivationRowFieldValueValidatorTest {

	private MassActivationRowFieldValueValidator validator = new MassActivationRowFieldValueValidator(
			Validation.buildDefaultValidatorFactory().getValidator());

	private Registry<ActivationRegistryRow> registry;

	@BeforeAll
	public void prepareTest() {

		Document validDocument = TestDataFactory.getValidDocument();
		ActivationRegistryRow validRow = new ActivationRegistryRow(validDocument);

		Document invalidDocument = new Document(
				null,
				"1",
				new Division(),
				"1",
				"123",
				"12345",
				"И",
				LocalDate.of(1900, 6, 1),
				LocalDate.now(),
				LocalDate.now(),
				true
		);		
		ActivationRegistryRow invalidRow = new ActivationRegistryRow(invalidDocument);
		
		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().add(validRow);
		registry.getCorrectRows().add(validRow);
		registry.getCorrectRows().add(invalidRow);
	}

	@Test
	public void doValidationTest() {
		validator.validate(registry);
		Assertions.assertEquals(2,registry.getCorrectRows().size());
		Assertions.assertEquals(1,registry.getBadRows().size());
		for (ActivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals(7, row.getErrors().size());
		}
	}

}
