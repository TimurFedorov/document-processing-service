package com.tfedorov.document_processing_service.services;

import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.model.DocumentHistory;
import com.tfedorov.document_processing_service.model.DocumentStatus;
import com.tfedorov.document_processing_service.repositories.DocumentHistoryRepository;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.service.impl.DocumentPersistenceServiceImpl;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.List;

@SpringBootTest(classes = DocumentPersistenceServiceImpl.class)
public class DocumentPersistenceServiceActivateTest {

	@Autowired
	private DocumentPersistenceService service;
	
	@MockitoBean
	private DocumentHistoryRepository historyRepository;
	
	@MockitoBean
	private DocumentRepository documentRepository;
	
	@Test
	public void shouldSaveDocumentsAndHistoryTest() {
		Document doc1 = new Document(
				null,
				"123456",
				new Division(),
				"123456789",
				"1234",
				"123456",
				"Иванов Иван Иванович",
				LocalDate.of(1980, 6, 1),
				LocalDate.now(),
				LocalDate.now().plusDays(10),
				true
		);

		Document doc2 = new Document(
				null,
				"1234567",
				new Division(),
				"0123456789",
				"1111",
				"654321",
				"Петров Петр Петрович",
				LocalDate.of(1985, 5, 5),
				LocalDate.now(),
				LocalDate.now().plusDays(10),
				true
		);
		
		ActivationRegistryRow row1 = new ActivationRegistryRow(doc1);
		ActivationRegistryRow row2 = new ActivationRegistryRow(doc2);
		
		service.activateDocuments(List.of(row1, row2), "managerLogin");

	    checkMethodsOrder();
	    checkHistoryRepositoryResult();
		checkDocumentRepositoryResult(doc1, doc2);
	}
	
	private void checkHistoryRepositoryResult() {
		 ArgumentCaptor<List<DocumentHistory>> historyCaptor = ArgumentCaptor.forClass(List.class);
		 Mockito.verify(historyRepository, Mockito.times(1)).saveAll(historyCaptor.capture());
		 Assertions.assertEquals(2,historyCaptor.getValue().size());
		    
		 for (DocumentHistory history : historyCaptor.getValue()) {
				Assertions.assertEquals(DocumentStatus.ACTIVE, history.getStatus());
				Assertions.assertEquals("managerLogin", history.getManagerLogin());
				Assertions.assertNotNull(history.getEventTime());
			 	Assertions.assertNotNull(history.getDocument());
			}
	}
	
	private void checkDocumentRepositoryResult(Document doc1, Document doc2) {
		ArgumentCaptor<List<Document>> actualDocCaptor = ArgumentCaptor.forClass(List.class);
	    Mockito.verify(documentRepository, Mockito.times(1)).saveAll(actualDocCaptor.capture());

		Assertions.assertEquals(List.of(doc1, doc2), actualDocCaptor.getValue());
	}
	
	private void checkMethodsOrder () {
		InOrder inOrder = Mockito.inOrder(documentRepository, historyRepository);
		inOrder.verify(documentRepository).saveAll(Mockito.anyList());
		inOrder.verify(historyRepository).saveAll(Mockito.anyList());
	}
}
