package com.tfedorov.document_processing_service.services;

import com.tfedorov.document_processing_service.excel.parser.ExcelRegistryParser;
import com.tfedorov.document_processing_service.model.Division;
import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.repositories.DivisionRepository;
import com.tfedorov.document_processing_service.service.ActivateDocsService;
import com.tfedorov.document_processing_service.service.DocumentPersistenceService;
import com.tfedorov.document_processing_service.service.impl.ActivateDocsServiceImpl;
import com.tfedorov.document_processing_service.validation.rows.MassRowsValidator;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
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

@SpringBootTest(classes = {ActivateDocsServiceImpl.class})
class ActivateDocsServiceTest {

    @Autowired
    private ActivateDocsService service;
    @MockitoBean
    private MassRowsValidator validator;
    @MockitoBean
    private ExcelRegistryParser parser;
    @MockitoBean
    private DivisionRepository divisionRepository;
    @MockitoBean
    private DocumentPersistenceService documentPersistenceService;

    @Test
    void shouldParseValidateAndPersistDocuments() throws Exception {
        Division division = new Division();
        Document document = new Document();
        ActivationRegistryRow row = new ActivationRegistryRow(document);
        MockMultipartFile file = new MockMultipartFile("file", "registry.xls", "application/vnd.ms-excel", new byte[]{1, 2, 3});

        Mockito.when(parser.parse(Mockito.any(InputStream.class))).thenReturn(new ArrayList<>(List.of(row)));
        Mockito.when(divisionRepository.getReferenceById((short) 1)).thenReturn(division);

        Registry<ActivationRegistryRow> registry = service.activateDocuments(file, (short) 1, "managerLogin");

        Assertions.assertEquals(1, registry.getCorrectRows().size());
        Assertions.assertEquals(division, row.getDocument().getDivision());

        Mockito.verify(validator).validate(registry);
        Mockito.verify(documentPersistenceService).activateDocuments(registry.getCorrectRows(), "managerLogin");
    }

}
