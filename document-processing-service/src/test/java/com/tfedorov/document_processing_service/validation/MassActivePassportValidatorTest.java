package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.dto.Passport;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActivePassportValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;

@SpringBootTest(classes = MassActivePassportValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassActivePassportValidatorTest {

	@Autowired
	private MassActivePassportValidator validator;

	@MockitoBean
	private DocumentRepository documentsRepository;

	private Registry<ActivationRegistryRow> registry;

	@BeforeAll
	public void prepareTest() {
		String series1 = "1234";
		String series2 = "1111";
		String series3 = "2222";
		String series4 = "3333";

		String number1 = "123456";
		String number2 = "111111";
		String number3 = "222222";
		String number4 = "333333";

		Document doc1 = new Document(null, null, null, null, series1, number1, null, null, null, null, null);
		Document doc2 = new Document(null, null, null, null, series2, number2, null, null, null, null, null);
		Document doc3 = new Document(null, null, null, null, series3, number3, null, null, null, null, null);
		Document doc4 = new Document(null, null, null, null, series4, number4, null, null, null, null, null);

		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));
		rows.add(new ActivationRegistryRow(doc3));
		rows.add(new ActivationRegistryRow(doc4));

		registry = new Registry<>();
		registry.getCorrectRows().addAll(rows);

		Set<String> passportNumbers = Set.of(number1, number2, number3, number4);
		Set<Passport> resultPassportSet = Set.of(new Passport(series2, number2));

		when(documentsRepository.findAllActivePassportsByNumbers(passportNumbers)).thenReturn(resultPassportSet);
	}

	@Test
	public void doValidationTest() {
		validator.validate(registry);

		Assertions.assertEquals(1, registry.getBadRows().size());
		Assertions.assertEquals(3, registry.getCorrectRows().size());

		for (ActivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals("В базе уже имеется активный документ с аналогичными паспортными данными", row.getErrors().get(0));
		}
	}
}
