package com.tfedorov.document_processing_service.web;

import jakarta.validation.Valid;
import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DeactivationRegistryRow extends AbstractRegistryRow {

	@Valid
	private DeactivationDocumentDTO document;
}
