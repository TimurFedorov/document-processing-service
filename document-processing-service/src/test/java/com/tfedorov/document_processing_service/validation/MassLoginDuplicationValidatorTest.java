package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.validation.rows.activation.MassLoginDuplicationValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = MassLoginDuplicationValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassLoginDuplicationValidatorTest {

	@Autowired
	private MassLoginDuplicationValidator validator;

	private Registry<ActivationRegistryRow> registry;

	private String login1 = "123456";
	private String login2 = "1234567";
	Document doc1 = new Document(null, null, null, login1, null, null, null, null, null, null, null);
	Document doc2 = new Document(null, null, null, login2, null, null, null, null, null, null, null);
	Document duplicatedDoc = new Document(null, null, null, login2, null, null, null, null, null, null, null);

	@Test
	public void doInvalidRegistryTest() {

		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));
		rows.add(new ActivationRegistryRow(duplicatedDoc));

		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);

		Exception exception = assertThrows(ExcelFileParserException.class, () -> validator.validate(registry));
		Assertions.assertEquals("В загружаемом файле имеются дубликаты логинов 1234567", exception.getMessage());
	}

	@Test
	public void doValidRegistryTest() {
		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));

		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);
		
		validator.validate(registry);

		Assertions.assertEquals(0, registry.getBadRows().size());
		Assertions.assertEquals(2, registry.getCorrectRows().size());
	}

}
