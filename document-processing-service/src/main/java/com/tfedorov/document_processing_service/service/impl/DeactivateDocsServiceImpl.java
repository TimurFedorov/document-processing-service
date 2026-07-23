package com.tfedorov.document_processing_service.service.impl;

import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.excel.parser.ExcelRegistryParser;
import com.tfedorov.document_processing_service.service.DeactivateDocsService;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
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
public class DeactivateDocsServiceImpl implements DeactivateDocsService {

	private final List<MassRowsValidator<DeactivationRegistryRow>> validators;
	private final ExcelRegistryParser<DeactivationRegistryRow> parser;
	private final DocumentPersistenceService documentPersistenceService;

	private static final Logger logger = LogManager.getLogger(DeactivateDocsServiceImpl.class);

	@Override
	public Registry<DeactivationRegistryRow> deactivateDocuments(MultipartFile file, String managerLogin) {
		try {
			logger.info("Чтение реестра от {}", managerLogin);
			Registry<DeactivationRegistryRow> registry = new Registry<>();
			registry.setCorrectRows(parser.parse(file.getInputStream()));
			logger.info("Получили {} записей, начинаем валидацию", registry.getCorrectRows().size());
			validators.forEach(validator -> validator.validate(registry));
			logger.info("Осталось {} записей, записываем в БД", registry.getCorrectRows().size());
			documentPersistenceService.deactivateDocuments(registry.getCorrectRows(), managerLogin);
			logger.info("Записи загружены");
			return registry;
		} catch (IOException e) {
			logger.info("Ошибка чтения файла: {}", e.getMessage(), e);
			throw new ExcelFileParserException("Ошибка чтения файла", e);
		}
	}
}
