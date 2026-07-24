package com.tfedorov.document_processing_service.validation.rows.activation;

import com.tfedorov.document_processing_service.dto.Passport;
import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Order(4)
@Component
public class MassPassportDuplicationValidator implements MassRowsValidator<ActivationRegistryRow> {

	@Override
	public void validate(Registry<ActivationRegistryRow> registry) {
		Set<Passport> uniquePassports = new HashSet<>(registry.getCorrectRows().size(), 1.0f);
		for (ActivationRegistryRow row : registry.getCorrectRows()) {
			Passport passport = new Passport(row.getDocument().getPassportSeries(), row.getDocument().getPassportNumber());

			if (!uniquePassports.add(passport))
				throw new ExcelFileParserException(String.format("В загружаемом файле имеются дубликаты паспортных данных: %s %s",passport.passportSeries(),passport.passportNumber()));
			
		}
	}

}