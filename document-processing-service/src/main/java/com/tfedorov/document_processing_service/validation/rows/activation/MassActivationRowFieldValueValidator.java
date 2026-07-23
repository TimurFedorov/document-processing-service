package com.tfedorov.document_processing_service.validation.rows.activation;

import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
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
public class MassActivationRowFieldValueValidator implements MassRowsValidator<ActivationRegistryRow> {

	private final Validator validator;

	@Override
	public void validate(Registry<ActivationRegistryRow> registry) {
		Iterator<ActivationRegistryRow> rowsIterator = registry.getCorrectRows().iterator();
		while(rowsIterator.hasNext()) {
			ActivationRegistryRow row = rowsIterator.next();
			Set<ConstraintViolation<ActivationRegistryRow>> errors = validator.validate(row);
			if (!isValid(errors)) {
				rowsIterator.remove();
				addRowToBadList(registry, row, errors);
			}
		}
	}
	
	private void addRowToBadList(Registry<ActivationRegistryRow> registry, ActivationRegistryRow row, Set<ConstraintViolation<ActivationRegistryRow>> errors) {
		row.getErrors().addAll(errors.stream().map(ConstraintViolation::getMessage).toList());
		registry.getBadRows().add(row);
	}
	
	private boolean isValid(Set<ConstraintViolation<ActivationRegistryRow>> errors) {
		return errors.isEmpty();
	}
	
}
