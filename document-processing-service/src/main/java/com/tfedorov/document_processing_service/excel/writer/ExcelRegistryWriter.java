package com.tfedorov.document_processing_service.excel.writer;

import com.tfedorov.document_processing_service.web.AbstractRegistryRow;

import java.util.List;

public interface ExcelRegistryWriter<T extends AbstractRegistryRow>{
		
	byte[] writeErrorReport(List<T> badRows);
	
}
