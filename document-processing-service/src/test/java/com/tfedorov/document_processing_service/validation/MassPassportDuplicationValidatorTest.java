package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.validation.rows.activation.MassPassportDuplicationValidator;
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

@SpringBootTest(classes = MassPassportDuplicationValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassPassportDuplicationValidatorTest {

	@Autowired
	private MassPassportDuplicationValidator validator;

	private Registry<ActivationRegistryRow> registry;

	private String series1 = "1234";
	private String number1 = "123456";

	private String series2 = "1111";
	private String number2 = "654321";

	Document doc1 = new Document(null, null, null, null, series1, number1, null, null, null, null, null);
	Document doc2 = new Document(null, null, null, null, series2, number2, null, null, null, null, null);
	Document duplicatedDoc = new Document(null, null, null, null, series2, number2, null, null, null, null, null);
	
	@Test
	public void doInvalidRegistryTest() {

		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));
		rows.add(new ActivationRegistryRow(duplicatedDoc));

		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);

		Exception exception = assertThrows(ExcelFileParserException.class, () -> validator.validate(registry));
		Assertions.assertEquals("В загружаемом файле имеются дубликаты паспортных данных: 1111 654321", exception.getMessage());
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
