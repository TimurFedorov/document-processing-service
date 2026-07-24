package com.tfedorov.document_processing_service.validation.rows;

import com.tfedorov.document_processing_service.web.AbstractRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;

public interface MassRowsValidator<T extends AbstractRegistryRow> {
	
	void validate(Registry<T> registry);

}
