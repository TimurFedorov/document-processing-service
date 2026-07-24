package com.tfedorov.document_processing_service.controller;

import com.tfedorov.document_processing_service.excel.writer.ExcelRegistryWriter;
import com.tfedorov.document_processing_service.service.DeactivateDocsService;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import com.tfedorov.document_processing_service.web.UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/deactivation")
public class DeactivationFileController extends AbstractRegistryFileController<DeactivationRegistryRow> {

	private final DeactivateDocsService deactivateDocsService;

	public DeactivationFileController(
			ExcelRegistryWriter<DeactivationRegistryRow> writer,
			UserInfo<DeactivationRegistryRow> userInfo,
			DeactivateDocsService deactivateDocsService) {

		super(writer, userInfo);
		this.deactivateDocsService = deactivateDocsService;
	}

	@GetMapping("/upload_file.html")
	public String showUploadPage() {
		return "deactivation_file_upload";
	}

	@PostMapping("/upload_file.do")
	public String deactivateDocuments(@RequestParam("file") MultipartFile file, HttpServletRequest request) {

		userInfo.setBadRows(null);
		userInfo.setCorrectRowsAmount(null);

		String login = checkAndGetRemoteLogin(request.getRemoteUser());

		Registry<DeactivationRegistryRow> registry = deactivateDocsService.deactivateDocuments(file, login);
		userInfo.setBadRows(registry.getBadRows());
		userInfo.setCorrectRowsAmount(registry.getCorrectRows().size());

		return "redirect:/deactivation/result";

	}

	@Override
	protected String getResultViewName() {
		return "deactivation_result";
	}

}
