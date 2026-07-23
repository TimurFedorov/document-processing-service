package com.tfedorov.document_processing_service.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DefaultController {
	
	@GetMapping()
	public String showIndexPage() {
		return "index";
	}
	
	@GetMapping("/app_access_denied.html")
	public String showErrorPage() {
		return "errors/app_access_denied";
	}
}
