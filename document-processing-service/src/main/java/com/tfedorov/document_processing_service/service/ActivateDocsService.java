package com.tfedorov.document_processing_service.service;

import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.springframework.web.multipart.MultipartFile;

public interface ActivateDocsService {

	Registry<ActivationRegistryRow> activateDocuments(MultipartFile file, Short divisionId, String managerLogin);
	
}