package com.tfedorov.document_processing_service.validation.rows.activation;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import com.tfedorov.document_processing_service.dto.Passport;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;

@Order(6)
@Component
@AllArgsConstructor
public class MassActivePassportValidator implements MassRowsValidator<ActivationRegistryRow> {

	private final DocumentRepository documentRepository;
	
	@Override
	@Transactional(readOnly=true, timeout = 120)
	public void validate(Registry<ActivationRegistryRow> registry) {
		if (registry.getCorrectRows() == null || registry.getCorrectRows().isEmpty())
		    return;
		
		Set<Passport> passports = getActivePassports(registry.getCorrectRows());
		Iterator<ActivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while(rowsIterator.hasNext()) {
			ActivationRegistryRow row = rowsIterator.next();
			if (!isValid(passports, row)) {
				rowsIterator.remove();
				addRowToBadList(registry, row);
			}
		}
	}
	
	private boolean isValid(Set<Passport> activePassports, ActivationRegistryRow row) {
		Passport passport = new Passport(
				row.getDocument().getPassportSeries(),
				row.getDocument().getPassportNumber()
		);
		return !activePassports.contains(passport);
	}
	
	
	private void addRowToBadList(Registry<ActivationRegistryRow> registry, ActivationRegistryRow row) {
		row.getErrors().add("В базе уже имеется активный документ с аналогичными паспортными данными");
		registry.getBadRows().add(row);
	}
	
	
	private Set<Passport> getActivePassports(List<ActivationRegistryRow> rows) {
		Set<String> passportNumbers = rows.stream().map(r -> r.getDocument().getPassportNumber()).collect(Collectors.toSet());
		return documentRepository.findAllActivePassportsByNumbers(passportNumbers);
	}
	
}
