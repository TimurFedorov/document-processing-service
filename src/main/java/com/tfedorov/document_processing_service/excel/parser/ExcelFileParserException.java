package com.tfedorov.document_processing_service.excel.parser;

public class ExcelFileParserException extends RuntimeException {

	private static final long serialVersionUID = -8224720980821804857L;

	public ExcelFileParserException(String message) {
		super(message);
	}

	public ExcelFileParserException(String message, Throwable cause) {
		super(message, cause);
	}

	public ExcelFileParserException(Throwable cause) {
		super(cause);
	}
}
