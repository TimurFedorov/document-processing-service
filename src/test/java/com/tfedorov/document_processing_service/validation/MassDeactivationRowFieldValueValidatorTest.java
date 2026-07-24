package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.validation.rows.deactivation.MassDeactivationRowFieldValueValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import jakarta.validation.Validation;
import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;

@TestInstance(Lifecycle.PER_CLASS)
public class MassDeactivationRowFieldValueValidatorTest {

	private MassDeactivationRowFieldValueValidator validator = new MassDeactivationRowFieldValueValidator(
			Validation.buildDefaultValidatorFactory().getValidator());

	private Registry<DeactivationRegistryRow> registry;

	@BeforeAll
	public void prepareTest() {
		
		DeactivationDocumentDTO validDocument = new DeactivationDocumentDTO(null, "123456", "123456789");

		DeactivationDocumentDTO invalidDocument = new DeactivationDocumentDTO(null, "1", "1");
		
		registry = new Registry<DeactivationRegistryRow>();
		registry.getCorrectRows().add(new DeactivationRegistryRow(validDocument));
		registry.getCorrectRows().add(new DeactivationRegistryRow(validDocument));
		registry.getCorrectRows().add(new DeactivationRegistryRow(invalidDocument));
	}

	@Test
	public void doValidationTest() {
		validator.validate(registry);
		Assertions.assertEquals(2, registry.getCorrectRows().size());
		Assertions.assertEquals(1, registry.getBadRows().size());
		for (DeactivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals(2, row.getErrors().size());
		}
	}

}
