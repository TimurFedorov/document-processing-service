package com.tfedorov.document_processing_service.excel.parser;

import com.tfedorov.document_processing_service.web.AbstractRegistryRow;

import java.io.InputStream;
import java.util.List;

public interface ExcelRegistryParser<T extends AbstractRegistryRow> {

	List<T> parse(InputStream inputStream);

}
