package com.tfedorov.document_processing_service.validation;

import static org.mockito.Mockito.when;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import com.tfedorov.document_processing_service.validation.rows.deactivation.MassDocumentForDeactivationValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;

@SpringBootTest(classes = MassDocumentForDeactivationValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassDocumentForDeactivationValidatorTest {
	
	@Autowired
	private MassDocumentForDeactivationValidator validator;
	
	@MockitoBean
	private DocumentRepository documentsRepository;
	
	private Registry<DeactivationRegistryRow> registry;
	
	@BeforeAll
	public void prepareTest() throws Exception {
		String login1 = "123456";
		String login2 = "1234567";
		String login3 = "12345678";

		String docNumber1 = "111111";
		String docNumber2 = "123456";
		String docNumber3 = "333333";

		DeactivationDocumentDTO doc1 = new DeactivationDocumentDTO(null, docNumber1, login1);
		DeactivationDocumentDTO doc2 = new DeactivationDocumentDTO(null, docNumber2, login2);
		DeactivationDocumentDTO doc3 = new DeactivationDocumentDTO(null, docNumber3, login3);

		DeactivationDocumentDTO dbDoc = new DeactivationDocumentDTO(1L, docNumber2, login2);

		List<DeactivationRegistryRow> rows = new LinkedList<>();
		rows.add(new DeactivationRegistryRow(doc1));
		rows.add(new DeactivationRegistryRow(doc2));
		rows.add(new DeactivationRegistryRow(doc3));
		
		registry = new Registry<DeactivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);

		Set<String> docNumbers = Set.of(docNumber1, docNumber2, docNumber3);
		Set<DeactivationDocumentDTO> resultSet = Set.of(dbDoc);

		when(documentsRepository.findAllActiveDeactivationDocsByDocNumbers(docNumbers)).thenReturn(resultSet);
	}
	
	@Test
	public void doValidationTest() {
		validator.validate(registry);
		Assertions.assertEquals(2,registry.getBadRows().size());
		Assertions.assertEquals(1,registry.getCorrectRows().size());
		
		Assertions.assertEquals(1L,registry.getCorrectRows().get(0).getDocument().getId());
		Assertions.assertEquals("123456", registry.getCorrectRows().get(0).getDocument().getDocNumber());
		Assertions.assertEquals("1234567", registry.getCorrectRows().get(0).getDocument().getLogin());

		
		for(DeactivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals("В базе отсутствует активный документ с данным логином и номером", row.getErrors().get(0));
		}
	}
	
}
