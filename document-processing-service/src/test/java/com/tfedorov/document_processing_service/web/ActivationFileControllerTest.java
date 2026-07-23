package com.tfedorov.document_processing_service.web;

import com.tfedorov.document_processing_service.controller.ActivationFileController;
import com.tfedorov.document_processing_service.excel.writer.ExcelRegistryWriter;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.service.ActivateDocsService;
import com.tfedorov.document_processing_service.service.DivisionService;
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
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ActivationFileController.class)
@AutoConfigureMockMvc(addFilters = false)
class ActivationFileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ActivateDocsService activateDocsService;
    @MockitoBean
    private DivisionService divisionService;
    @MockitoBean
    private ExcelRegistryWriter writer;
    @MockitoBean
    private UserInfo userInfo;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        session.setNew(false);
    }

    @Test
    void shouldShowUploadPage() throws Exception {
        Mockito.when(divisionService.getDivisionsForGui()).thenReturn(Map.of((short) 1, "Тест GUI"));

        mockMvc.perform(get("/activation/upload_file.html"))
                .andExpect(status().isOk())
                .andExpect(view().name("activation_file_upload"))
                .andExpect(model().attributeExists("divisions"));
    }

    @Test
    void shouldUploadFileAndRedirectToResult() throws Exception {
        Registry<ActivationRegistryRow> registry = new Registry<>();
        registry.setCorrectRows(List.of(new ActivationRegistryRow(new Document())));
        registry.setBadRows(List.of());
        MockMultipartFile file = new MockMultipartFile("file", "registry.xls", "application/vnd.ms-excel", new byte[]{1, 2, 3});

        Mockito.when(activateDocsService.activateDocuments(
                Mockito.any(MultipartFile.class),
                Mockito.eq((short) 1),
                Mockito.eq("managerLogin")
        )).thenReturn(registry);

        mockMvc.perform(multipart("/activation/upload_file.do")
                        .file(file)
                        .param("divisionId", "1")
                        .with(request -> {
                            request.setRemoteUser("RCCF\\managerLogin");
                            return request;
                        }))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/activation/result"));

        Mockito.verify(activateDocsService).activateDocuments(Mockito.any(MultipartFile.class), Mockito.eq((short) 1), Mockito.eq("managerLogin"));
        Mockito.verify(userInfo).setBadRows(null);
        Mockito.verify(userInfo).setCorrectRowsAmount(null);
        Mockito.verify(userInfo).setBadRows(registry.getBadRows());
        Mockito.verify(userInfo).setCorrectRowsAmount(1);
    }

    @Test
    void shouldShowResultPage() throws Exception {
        Mockito.when(userInfo.getCorrectRowsAmount()).thenReturn(2);
        Mockito.when(userInfo.getBadRows()).thenReturn(List.of(new ActivationRegistryRow(new Document())));

        mockMvc.perform(get("/activation/result").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("activation_result"))
                .andExpect(model().attribute("correctRowsSize", 2))
                .andExpect(model().attribute("badRowsSize", 1));
    }

    @Test
    void shouldDownloadErrorReport() throws Exception {
        List<ActivationRegistryRow> badRows = List.of(new ActivationRegistryRow(new Document()));
        byte[] reportContent = new byte[]{1, 2, 3};

        Mockito.when(userInfo.getBadRows()).thenReturn(badRows);
        Mockito.when(writer.writeErrorReport(badRows)).thenReturn(reportContent);

        mockMvc.perform(get("/activation/result/downloadFile").session(session))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        Matchers.containsString("attachment; filename=")
                ))
                .andExpect(content().bytes(reportContent));
    }
}