package com.tfedorov.document_processing_service.web;

import com.tfedorov.document_processing_service.model.Document;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ActivationRegistryRow extends AbstractRegistryRow {

	@Valid
	private Document document;
}
