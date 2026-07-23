package com.tfedorov.document_processing_service.controller;

import com.tfedorov.document_processing_service.excel.writer.ExcelFileWriterException;
import com.tfedorov.document_processing_service.excel.writer.ExcelRegistryWriter;
import com.tfedorov.document_processing_service.web.AbstractRegistryRow;
import com.tfedorov.document_processing_service.web.UserInfo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public abstract class AbstractRegistryFileController<T extends AbstractRegistryRow> {

    protected final ExcelRegistryWriter<T> writer;
    protected final UserInfo<T> userInfo;

    protected abstract String getResultViewName();

    protected AbstractRegistryFileController(ExcelRegistryWriter<T> writer, UserInfo<T> userInfo) {
        this.writer = writer;
        this.userInfo = userInfo;
    }

    @GetMapping("/result")
    public String getResultPage(ModelMap model) {
        model.addAttribute("correctRowsSize", userInfo.getCorrectRowsAmount());
        model.addAttribute("badRowsSize", userInfo.getBadRows() == null ? 0 : userInfo.getBadRows().size());
        return getResultViewName();
    }

    @GetMapping("/result/downloadFile")
    public void getFile(HttpServletResponse response) {
        try {
            String fileName = URLEncoder.encode("Ошибки_загрузки_реестра_" + LocalDate.now() + ".xls", StandardCharsets.UTF_8);

            response.setLocale(new java.util.Locale("ru", "RU"));
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/vnd.ms-excel");
            response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);

            byte[] binaryContent = writer.writeErrorReport(userInfo.getBadRows());
            response.setContentLength(binaryContent.length);
            response.getOutputStream().write(binaryContent);

            response.getOutputStream().flush();
        } catch (IOException e) {
            throw new ExcelFileWriterException("Ошибка записи файла");
        }
    }

    protected String checkAndGetRemoteLogin(String login){
        if (login == null)
            throw new SecurityException("Не удалось получить логин доменного пользователя");
        return login.replace("RCCF\\", "");
    }
}
