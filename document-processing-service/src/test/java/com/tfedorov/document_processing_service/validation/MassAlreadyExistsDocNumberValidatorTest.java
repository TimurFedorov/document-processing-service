package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.activation.MassAlreadyExistsDocNumberValidator;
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

@SpringBootTest(classes = MassAlreadyExistsDocNumberValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassAlreadyExistsDocNumberValidatorTest {
	

	@Autowired
	private MassAlreadyExistsDocNumberValidator validator;
	
	@MockitoBean
	private DocumentRepository documentsRepository;
	
	private Registry<ActivationRegistryRow> registry;
		
	@BeforeAll
	public void prepareTest() {
		String docNumber1 = "123456";
		String docNumber2 = "1234567";
		String docNumber3 = "12345678";
		String docNumber4 = "123456789";
		
		Set<String> docNums = Set.of(docNumber1,docNumber2,docNumber3,docNumber4);

		Document doc1 = new Document(null, docNumber1, null, null, null, null, null, null, null, null, null);
		Document doc2 = new Document(null, docNumber2, null, null, null, null, null, null, null, null, null);
		Document doc3 = new Document(null, docNumber3, null, null, null, null, null, null, null, null, null);
		Document doc4 = new Document(null, docNumber4, null, null, null, null, null, null, null, null, null);

		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));
		rows.add(new ActivationRegistryRow(doc3));
		rows.add(new ActivationRegistryRow(doc4));
		
		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);
		
		Set<String> resultDocNumberSet = Set.of(docNumber3);
		
		when(documentsRepository.findAllDocNumber(docNums)).thenReturn(resultDocNumberSet);
	}
	
	@Test
	public void doValidationTest() {
		validator.validate(registry);
		Assertions.assertEquals(registry.getBadRows().size(),1);
		Assertions.assertEquals(registry.getCorrectRows().size(),3);
		for(ActivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals("В базе уже имеется документ с данным номером", row.getErrors().get(0));
		}
	}

}
