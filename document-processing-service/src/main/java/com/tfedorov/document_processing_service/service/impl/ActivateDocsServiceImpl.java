package com.tfedorov.document_processing_service.service.impl;

import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.excel.parser.ExcelRegistryParser;
import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.repositories.DivisionRepository;
import com.tfedorov.document_processing_service.service.ActivateDocsService;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import lombok.AllArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@AllArgsConstructor
public class ActivateDocsServiceImpl implements ActivateDocsService {

	private final List<MassRowsValidator<ActivationRegistryRow>> validators;
	private final ExcelRegistryParser<ActivationRegistryRow> parser;
	private final DivisionRepository divisionRepository;
	private final DocumentPersistenceService documentPersistenceService;

	private static final Logger logger = LogManager.getLogger(ActivateDocsServiceImpl.class);

	@Override
	public Registry<ActivationRegistryRow> activateDocuments(MultipartFile file, Short divisionId, String managerLogin) {
		try {
			logger.info("Чтение реестра от {}", managerLogin);
			Registry<ActivationRegistryRow> registry = new Registry<>();
			registry.setCorrectRows(parser.parse(file.getInputStream()));
			logger.info("Подстановка подразделения {} в документы", divisionId);
			Division divisionRef = divisionRepository.getReferenceById(divisionId);
			registry.getCorrectRows().forEach(row -> row.getDocument().setDivision(divisionRef));
			logger.info("Получили {} записей, начинаем валидацию", registry.getCorrectRows().size());
			validators.forEach(validator -> validator.validate(registry));
			logger.info("Осталось {} записей, записываем в БД", registry.getCorrectRows().size());
			documentPersistenceService.activateDocuments(registry.getCorrectRows(), managerLogin);
			logger.info("Записи загружены");
			return registry;
		} catch (IOException e) {
			logger.info("Ошибка чтения файла: {}", e.getMessage(), e);
			throw new ExcelFileParserException("Ошибка чтения файла", e);
		}
	}

}
