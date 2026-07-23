package com.tfedorov.document_processing_service.web.exceptions;

import org.springframework.web.HttpSessionRequiredException;

public class HttpSessionExpiredException extends HttpSessionRequiredException {

	private static final long serialVersionUID = -7554336555479625370L;
	
	public HttpSessionExpiredException(String msg) {
		super(msg);
	}

}
