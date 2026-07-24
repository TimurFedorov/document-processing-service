package com.tfedorov.document_processing_service.validation;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.activation.MassActiveLoginsValidator;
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

@SpringBootTest(classes = MassActiveLoginsValidator.class)
@TestInstance(Lifecycle.PER_CLASS)
public class MassActiveLoginsValidatorTest {
	
	@Autowired
	private MassActiveLoginsValidator validator;
	
	@MockitoBean
	private DocumentRepository documentsRepository;
	
	private Registry<ActivationRegistryRow> registry;
	
	@BeforeAll
	public void prepareTest() {
		String login1 = "123456";
		String login2 = "1234567";
		String login3 = "12345678";
		String login4 = "123456789";
		
		Document doc1 = new Document(null, null, null, login1, null, null, null, null, null, null, null);
		Document doc2 = new Document(null, null, null, login2, null, null, null, null, null, null, null);
		Document doc3 = new Document(null, null, null, login3, null, null, null, null, null, null, null);
		Document doc4 = new Document(null, null, null, login4, null, null, null, null, null, null, null);
		
		List<ActivationRegistryRow> rows = new LinkedList<>();
		rows.add(new ActivationRegistryRow(doc1));
		rows.add(new ActivationRegistryRow(doc2));
		rows.add(new ActivationRegistryRow(doc3));
		rows.add(new ActivationRegistryRow(doc4));
		
		registry = new Registry<ActivationRegistryRow>();
		registry.getCorrectRows().addAll(rows);
		
		Set<String> logins = Set.of(login1,login2,login3,login4);
		Set<String> resulLoginSet = Set.of(login2);
		
		when(documentsRepository.findAllActiveLogins(logins)).thenReturn(resulLoginSet);
	}
	
	@Test
	public void doValidationTest() {
		validator.validate(registry);
		Assertions.assertEquals(registry.getBadRows().size(),1);
		Assertions.assertEquals(registry.getCorrectRows().size(),3);
		for(ActivationRegistryRow row : registry.getBadRows()) {
			Assertions.assertEquals("В базе уже имеется активный документ с данным логином", row.getErrors().get(0));
		}
	}

}
