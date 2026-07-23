package com.tfedorov.document_processing_service.validation.rows.activation;

import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Order(2)
@Component
public class MassDocNumberDuplicationValidator implements MassRowsValidator<ActivationRegistryRow> {

	@Override
	public void validate(Registry<ActivationRegistryRow> registry) {
		Set<String> uniqueLogins = new HashSet<>(registry.getCorrectRows().size(), 1.0f);
		for (ActivationRegistryRow row : registry.getCorrectRows()) {
			if (!uniqueLogins.add(row.getDocument().getDocNumber()))
				throw new ExcelFileParserException("В загружаемом файле имеются дубликаты номеров документов " + row.getDocument().getDocNumber());
		}
	}
	
}
