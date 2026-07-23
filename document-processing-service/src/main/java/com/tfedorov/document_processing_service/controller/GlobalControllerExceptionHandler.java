package com.tfedorov.document_processing_service.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import com.tfedorov.document_processing_service.excel.writer.ExcelFileWriterException;
import com.tfedorov.document_processing_service.web.exceptions.HttpSessionExpiredException;

@ControllerAdvice
public class GlobalControllerExceptionHandler {

	private static final Logger logger = LogManager.getLogger(GlobalControllerExceptionHandler.class);

	@ExceptionHandler(ExcelFileParserException.class)
	public ModelAndView handleExcelFileParserException(ExcelFileParserException ex) {
		ModelAndView model = new ModelAndView("errors/excel_error");
		model.setStatus(HttpStatus.BAD_REQUEST);
		model.getModel().put("errorMessage", ex.getMessage());
		return model;
	}

	@ExceptionHandler(ExcelFileWriterException.class)
	public ModelAndView handleExcelFileWriterException(ExcelFileWriterException ex) {
		ModelAndView model = new ModelAndView("errors/excel_error");
		model.setStatus(HttpStatus.BAD_REQUEST);
		model.getModel().put("errorMessage", ex.getMessage());
		return model;
	}

	@ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
	@ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
	public String handleMethodNotSupportedException(HttpServletRequest req, HttpRequestMethodNotSupportedException ex) {
		return "errors/method_not_supported";
	}

	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ExceptionHandler(HttpSessionExpiredException.class)
	public String handleHttpSessionExpiredException(HttpServletRequest req, HttpSessionExpiredException ex) {
		return "errors/session_expired";
	}

	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	@ExceptionHandler(Throwable.class)
	public String handleInternalServerError(HttpServletRequest req, Throwable ex) {
		logger.error("На странице: {} произошла ошибка: {}", req.getRequestURL(), ex.getLocalizedMessage(), ex);
		return "errors/500";
	}

}
