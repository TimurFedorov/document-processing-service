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

@Order(5)
@Component
@AllArgsConstructor
public class MassActiveLoginsValidator implements MassRowsValidator<ActivationRegistryRow> {

	private final DocumentRepository documentRepository;

	@Override
	@Transactional(readOnly=true, timeout = 120)
	public void validate(Registry<ActivationRegistryRow> registry) {
		if (registry.getCorrectRows() == null || registry.getCorrectRows().isEmpty())
		    return;
		
		Set<String> logins = getActiveLogins(registry.getCorrectRows());
		Iterator<ActivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while(rowsIterator.hasNext()) {
			ActivationRegistryRow row = rowsIterator.next();
			if (!isValid(logins, row)) {
				rowsIterator.remove();
				addRowToBadList(registry, row);
			}
		}
	}
	
	private void addRowToBadList(Registry<ActivationRegistryRow> registry, ActivationRegistryRow row) {
		row.getErrors().add("В базе уже имеется активный документ с данным логином");
		registry.getBadRows().add(row);
	}
	
	private boolean isValid(Set<String> logins, ActivationRegistryRow row) {
		return !logins.contains(row.getDocument().getLogin());
	}
	
	private Set<String> getActiveLogins(List<ActivationRegistryRow> rows) {
		Set<String> loginsForQuery = rows.stream().map(row -> row.getDocument().getLogin()).collect(Collectors.toSet());
		return documentRepository.findAllActiveLogins(loginsForQuery);
	}
	
}
