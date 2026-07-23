package com.tfedorov.document_processing_service.service.impl;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.model.DocumentHistory;
import com.tfedorov.document_processing_service.model.DocumentStatus;
import com.tfedorov.document_processing_service.repositories.DocumentHistoryRepository;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class DocumentPersistenceServiceImpl implements DocumentPersistenceService {

    private final DocumentRepository documentRepository;
    private final DocumentHistoryRepository historyRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, timeout = 120)
    public void activateDocuments(List<ActivationRegistryRow> rows, String managerLogin) {
        if (rows == null || rows.isEmpty())
            return;

        List<DocumentHistory> docHistoryList = new ArrayList<>(rows.size());
        List<Document> documents = new ArrayList<>(rows.size());
        LocalDateTime now = LocalDateTime.now();

        for (ActivationRegistryRow row : rows) {
            Document document = row.getDocument();
            documents.add(document);
            docHistoryList.add(new DocumentHistory(null, now, document, DocumentStatus.ACTIVE, managerLogin));
        }

        documentRepository.saveAll(documents);
        historyRepository.saveAll(docHistoryList);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, timeout = 120)
    public void deactivateDocuments(List<DeactivationRegistryRow> rows, String managerLogin) {
        if (rows == null || rows.isEmpty())
            return;

        List<DocumentHistory> docHistoryList = new ArrayList<>(rows.size());
        List<Long> docIds = new ArrayList<>(rows.size());
        LocalDateTime nowDateTime = LocalDateTime.now();

        for (DeactivationRegistryRow row : rows){
            Long docId = row.getDocument().getId();
            docHistoryList.add(new DocumentHistory(null, nowDateTime, documentRepository.getReferenceById(docId), DocumentStatus.DEACTIVE, managerLogin));
            docIds.add(docId);
        }

        documentRepository.deactivateDocumentsByIds(docIds);
        historyRepository.saveAll(docHistoryList);

    }

}
