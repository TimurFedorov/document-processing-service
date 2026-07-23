package com.tfedorov.document_processing_service.services;

import java.util.List;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.model.DocumentHistory;
import com.tfedorov.document_processing_service.service.DeactivateDocsService;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.service.impl.DeactivateDocsServiceImpl;
import com.tfedorov.document_processing_service.service.impl.DocumentPersistenceServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.tfedorov.document_processing_service.model.DocumentStatus;
import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.repositories.DocumentHistoryRepository;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;

@SpringBootTest(classes = DocumentPersistenceServiceImpl.class)
public class DocumentPersistenceServiceDeactivateTest {
	
	@Autowired
	private DocumentPersistenceService service;
	
	@MockitoBean
	private DocumentHistoryRepository historyRepository;
	
	@MockitoBean
	private DocumentRepository documentRepository;
	
	@Test
	public void shouldDeactivateDocumentsAndSaveHistoryTest() throws Exception{
		
		DeactivationDocumentDTO doc1 = new DeactivationDocumentDTO(11L, "123456", "login1");
		DeactivationDocumentDTO doc2 = new DeactivationDocumentDTO(22L, "1234567", "login2");

		DeactivationRegistryRow row1 = new DeactivationRegistryRow(doc1);
		DeactivationRegistryRow row2 = new DeactivationRegistryRow(doc2);

		Mockito.when(documentRepository.getReferenceById(11L)).thenReturn(createDocument(11L));
		Mockito.when(documentRepository.getReferenceById(22L)).thenReturn(createDocument(22L));

		service.deactivateDocuments(List.of(row1, row2), "managerLogin");

		checkMethodsOrder();
		checkHistoryRepositoryResult();
		checkDocRepositoryResult();
		
	}
	
	private void checkHistoryRepositoryResult() {
		ArgumentCaptor<List<DocumentHistory>> historyCaptor = ArgumentCaptor.forClass(List.class);
		Mockito.verify(historyRepository, Mockito.times(1)).saveAll(historyCaptor.capture());
		Assertions.assertEquals(2,historyCaptor.getValue().size());

		for (DocumentHistory history : historyCaptor.getValue()) {
			Assertions.assertEquals(DocumentStatus.DEACTIVE, history.getStatus());
			Assertions.assertEquals("managerLogin", history.getManagerLogin());
			Assertions.assertNotNull(history.getEventTime());

			boolean isCorrectDocId = history.getDocument().getId().equals(11L) ||
									 history.getDocument().getId().equals(22L);
			Assertions.assertTrue(isCorrectDocId);
		 }
	}
	
	private void checkDocRepositoryResult() {
		ArgumentCaptor<List<Long>> docIdsCaptor = ArgumentCaptor.forClass(List.class);
	    Mockito.verify(documentRepository, Mockito.times(1)).deactivateDocumentsByIds(docIdsCaptor.capture());

		Assertions.assertEquals(List.of(11L, 22L), docIdsCaptor.getValue());
	}

	private void checkMethodsOrder() {
		InOrder inOrder = Mockito.inOrder(documentRepository, historyRepository);

		inOrder.verify(documentRepository).deactivateDocumentsByIds(Mockito.anyList());
		inOrder.verify(historyRepository).saveAll(Mockito.anyList());
	}

	private Document createDocument(Long id) {
		Document document = new Document();
		document.setId(id);
		return document;
	}
}
