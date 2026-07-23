package com.tfedorov.document_processing_service.validation.rows.deactivation;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.repositories.DocumentRepository;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import lombok.AllArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Order(2)
@Component
@AllArgsConstructor
public class MassDocumentForDeactivationValidator implements MassRowsValidator<DeactivationRegistryRow> {

	private final DocumentRepository documentsRepository;

	@Override
	@Transactional(readOnly = true, timeout = 120)
	public void validate(Registry<DeactivationRegistryRow> registry) {
		if (registry.getCorrectRows() == null || registry.getCorrectRows().isEmpty())
			return;

		Map<String, DeactivationDocumentDTO> activeDocs = getActiveDocsByDocNumber(registry.getCorrectRows());

		Iterator<DeactivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while (rowsIterator.hasNext()) {
			DeactivationRegistryRow row = rowsIterator.next();

			DeactivationDocumentDTO dbDocument = activeDocs.get(row.getDocument().getDocNumber());

			if (dbDocument != null && dbDocument.getLogin().equals(row.getDocument().getLogin())) {
				row.setDocument(dbDocument);
			} else {
				rowsIterator.remove();
				addRowToBadList(registry, row);
			}
		}
	}
	
	private void addRowToBadList(Registry<DeactivationRegistryRow> registry, DeactivationRegistryRow row) {
		row.getErrors().add("В базе отсутствует активный документ с данным логином и номером");
		registry.getBadRows().add(row);
	}
	
	private Map<String, DeactivationDocumentDTO> getActiveDocsByDocNumber(List<DeactivationRegistryRow> rows) {
		Set<String> docNumbersForQuery = rows.stream().map(row -> row.getDocument().getDocNumber()).collect(Collectors.toSet());
		return documentsRepository.findAllActiveDeactivationDocsByDocNumbers(docNumbersForQuery)
				.stream().collect(Collectors.toMap(DeactivationDocumentDTO::getDocNumber, Function.identity()));
	}
	
}
