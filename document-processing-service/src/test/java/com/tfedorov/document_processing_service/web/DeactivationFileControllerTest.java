package com.tfedorov.document_processing_service.web;

import com.tfedorov.document_processing_service.controller.DeactivationFileController;
import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.excel.writer.ExcelRegistryWriter;
import com.tfedorov.document_processing_service.service.DeactivateDocsService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
@WebMvcTest(DeactivationFileController.class)
@AutoConfigureMockMvc(addFilters = false)
class DeactivationFileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeactivateDocsService deactivateDocsService;
    @MockitoBean
    private ExcelRegistryWriter<DeactivationRegistryRow> writer;
    @MockitoBean
    private UserInfo<DeactivationRegistryRow> userInfo;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        session.setNew(false);
    }

    @Test
    void shouldShowUploadPage() throws Exception {
        mockMvc.perform(get("/deactivation/upload_file.html"))
                .andExpect(status().isOk())
                .andExpect(view().name("deactivation_file_upload"));
    }

    @Test
    void shouldUploadFileAndRedirectToResult() throws Exception {
        Registry<DeactivationRegistryRow> registry = new Registry<>();
        registry.setCorrectRows(List.of(new DeactivationRegistryRow(new DeactivationDocumentDTO())));
        registry.setBadRows(List.of());
        MockMultipartFile file = new MockMultipartFile("file", "registry.xls", "application/vnd.ms-excel", new byte[]{1, 2, 3});

        Mockito.when(deactivateDocsService.deactivateDocuments(
                Mockito.any(MultipartFile.class),
                Mockito.eq("managerLogin")
        )).thenReturn(registry);

        mockMvc.perform(multipart("/deactivation/upload_file.do")
                        .file(file)
                        .with(request -> {
                            request.setRemoteUser("RCCF\\managerLogin");
                            return request;
                        }))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/deactivation/result"));

        Mockito.verify(deactivateDocsService).deactivateDocuments(Mockito.any(MultipartFile.class), Mockito.eq("managerLogin"));
        Mockito.verify(userInfo).setBadRows(null);
        Mockito.verify(userInfo).setCorrectRowsAmount(null);
        Mockito.verify(userInfo).setBadRows(registry.getBadRows());
        Mockito.verify(userInfo).setCorrectRowsAmount(1);
    }

    @Test
    void shouldShowResultPage() throws Exception {
        Mockito.when(userInfo.getCorrectRowsAmount()).thenReturn(2);
        Mockito.when(userInfo.getBadRows()).thenReturn(List.of(new DeactivationRegistryRow(new DeactivationDocumentDTO())));

        mockMvc.perform(get("/deactivation/result").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("deactivation_result"))
                .andExpect(model().attribute("correctRowsSize", 2))
                .andExpect(model().attribute("badRowsSize", 1));
    }

    @Test
    void shouldDownloadErrorReport() throws Exception {
        List<DeactivationRegistryRow> badRows = List.of(new DeactivationRegistryRow(new DeactivationDocumentDTO()));
        byte[] reportContent = {1, 2, 3};

        Mockito.when(userInfo.getBadRows()).thenReturn(badRows);
        Mockito.when(writer.writeErrorReport(badRows)).thenReturn(reportContent);

        mockMvc.perform(get("/deactivation/result/downloadFile").session(session))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        Matchers.containsString("attachment; filename=")))
                .andExpect(content().bytes(reportContent));
    }
}
