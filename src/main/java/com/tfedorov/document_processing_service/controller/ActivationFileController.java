package com.tfedorov.document_processing_service.controller;

import com.tfedorov.document_processing_service.excel.writer.ExcelRegistryWriter;
import com.tfedorov.document_processing_service.service.ActivateDocsService;
import com.tfedorov.document_processing_service.service.DivisionService;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import com.tfedorov.document_processing_service.web.UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/activation")
public class ActivationFileController extends AbstractRegistryFileController<ActivationRegistryRow> {

    private final ActivateDocsService activateDocsService;
    private final DivisionService divisionService;

    public ActivationFileController(
            ExcelRegistryWriter<ActivationRegistryRow> writer,
            UserInfo<ActivationRegistryRow> userInfo,
            ActivateDocsService activateDocsService,
            DivisionService divisionService) {

        super(writer, userInfo);
        this.activateDocsService = activateDocsService;
        this.divisionService = divisionService;
    }

    @GetMapping("/upload_file.html")
    public String showUploadPage(ModelMap model) {
        model.addAttribute("divisions", divisionService.getDivisionsForGui());
        return "activation_file_upload";
    }

    @PostMapping("/upload_file.do")
    public String activateDocuments(@RequestParam("file") MultipartFile file,
                                    @RequestParam("divisionId") Short divisionId, HttpServletRequest request) {

        userInfo.setBadRows(null);
        userInfo.setCorrectRowsAmount(null);

        String login = checkAndGetRemoteLogin(request.getRemoteUser());
        Registry<ActivationRegistryRow> registry = activateDocsService.activateDocuments(file, divisionId, login);
        userInfo.setBadRows(registry.getBadRows());
        userInfo.setCorrectRowsAmount(registry.getCorrectRows().size());

        return "redirect:/activation/result";
    }

    @Override
    protected String getResultViewName() {
        return "activation_result";
    }

}
