package com.tfedorov.document_processing_service.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class SessionController {

	@GetMapping("/session_management/end.do")
	public String endSession(HttpSession httpSession) {

		if (httpSession != null)
			httpSession.invalidate();

		return "session_end";
	}
}
