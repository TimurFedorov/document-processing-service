package com.tfedorov.document_processing_service.services;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.excel.parser.ExcelRegistryParser;
import com.tfedorov.document_processing_service.service.DeactivateDocsService;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.service.impl.DeactivateDocsServiceImpl;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;
import com.tfedorov.document_processing_service.web.Registry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(classes = DeactivateDocsServiceImpl.class)
class DeactivateDocsServiceTest {

    @Autowired
    private DeactivateDocsService service;
    @MockitoBean
    private ExcelRegistryParser parser;
    @MockitoBean
    private DocumentPersistenceService documentPersistenceService;
    @MockitoBean
    private MassRowsValidator validator;

    @Test
    void shouldParseValidateAndPersistDocuments() throws Exception {

        DeactivationDocumentDTO document = new DeactivationDocumentDTO(1L, "123456", "login");
        DeactivationRegistryRow row = new DeactivationRegistryRow(document);
        MockMultipartFile file = new MockMultipartFile("file", "registry.xls", "application/vnd.ms-excel", new byte[]{1, 2, 3});

        Mockito.when(parser.parse(Mockito.any(InputStream.class))).thenReturn(new ArrayList<>(List.of(row)));

        Registry<DeactivationRegistryRow> registry = service.deactivateDocuments(file, "managerLogin");

        Assertions.assertEquals(1, registry.getCorrectRows().size());

        Mockito.verify(parser).parse(Mockito.any(InputStream.class));
        Mockito.verify(validator).validate(registry);
        Mockito.verify(documentPersistenceService).deactivateDocuments(registry.getCorrectRows(), "managerLogin");
    }

}
