package com.tfedorov.document_processing_service.service;

import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.springframework.web.multipart.MultipartFile;

public interface DeactivateDocsService {

	Registry<DeactivationRegistryRow> deactivateDocuments(MultipartFile file, String managerLogin);
	
}