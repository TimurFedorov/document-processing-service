package com.tfedorov.document_processing_service.service;

import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;

import java.util.List;

public interface DocumentPersistenceService {

    void activateDocuments(List<ActivationRegistryRow> rows, String managerLogin);

    void deactivateDocuments(List<DeactivationRegistryRow> rows, String managerLogin);

}
