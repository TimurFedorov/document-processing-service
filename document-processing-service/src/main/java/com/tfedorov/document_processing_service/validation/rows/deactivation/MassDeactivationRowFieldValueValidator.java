package com.tfedorov.document_processing_service.validation.rows.deactivation;

import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Set;

@Order(1)
@Component
@AllArgsConstructor
public class MassDeactivationRowFieldValueValidator implements MassRowsValidator<DeactivationRegistryRow> {

	private final Validator validator;

	@Override
	public void validate(Registry<DeactivationRegistryRow> registry) {
		Iterator<DeactivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while(rowsIterator.hasNext()) {
			DeactivationRegistryRow row = rowsIterator.next();
			Set<ConstraintViolation<DeactivationRegistryRow>> errors = validator.validate(row);
			if (!isValid(errors)) {
				rowsIterator.remove();
				addRowToBadList(registry, row, errors);
			}
		}
	}
	
	private void addRowToBadList(Registry<DeactivationRegistryRow> registry, DeactivationRegistryRow row, Set<ConstraintViolation<DeactivationRegistryRow>> errors) {
		row.getErrors().addAll(errors.stream().map(ConstraintViolation::getMessage).toList());
		registry.getBadRows().add(row);
	}
	
	private boolean isValid(Set<ConstraintViolation<DeactivationRegistryRow>> errors) {
		return errors.isEmpty();
	}
	
}
