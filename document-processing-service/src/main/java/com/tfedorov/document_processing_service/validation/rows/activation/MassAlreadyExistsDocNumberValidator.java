package com.tfedorov.document_processing_service.validation.rows.activation;

import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import lombok.AllArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Order(7)
@Component
@AllArgsConstructor
public class MassAlreadyExistsDocNumberValidator implements MassRowsValidator<ActivationRegistryRow> {
	
	private final DocumentRepository documentRepository;

	@Override
	@Transactional(readOnly=true, timeout = 120)
	public void validate(Registry<ActivationRegistryRow> registry) {
		if (registry.getCorrectRows() == null || registry.getCorrectRows().isEmpty())
			return;

		Set<String> docNumbers = getExistingDocNumbers(registry.getCorrectRows());
		Iterator<ActivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while(rowsIterator.hasNext()) {
			ActivationRegistryRow row = rowsIterator.next();
			if (!isValid(docNumbers, row)) {
				rowsIterator.remove();
				addRowToBadList(registry, row);
			}
		}
	}
	
	private void addRowToBadList(Registry<ActivationRegistryRow> registry, ActivationRegistryRow row) {
		row.getErrors().add("В базе уже имеется документ с данным номером");
		registry.getBadRows().add(row);
	}
	
	private boolean isValid(Set<String> docNumbers, ActivationRegistryRow row) {
		return docNumbers.contains(row.getDocument().getDocNumber())==Boolean.FALSE;
	}
	
	private Set<String> getExistingDocNumbers(List<ActivationRegistryRow> rows) {
		Set<String> docNumbersForQuery = rows.stream().map(row -> row.getDocument().getDocNumber()).collect(Collectors.toSet());
		return documentRepository.findAllDocNumber(docNumbersForQuery);
	}
	
}
