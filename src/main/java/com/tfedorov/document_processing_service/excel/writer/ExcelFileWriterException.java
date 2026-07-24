package com.tfedorov.document_processing_service.excel.writer;

public class ExcelFileWriterException extends RuntimeException {

	private static final long serialVersionUID = -8224720980821804857L;

	public ExcelFileWriterException(String message) {
		super(message);
	}

	public ExcelFileWriterException(String message, Throwable cause) {
		super(message, cause);
	}

	public ExcelFileWriterException(Throwable cause) {
		super(cause);
	}
}
