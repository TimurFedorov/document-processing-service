package com.tfedorov.document_processing_service.excel.parser;

import org.springframework.stereotype.Component;

import com.tfedorov.document_processing_service.dto.DeactivationDocumentDTO;
import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;

@Component
public class DeactivationRegistryRowExcelParser extends AbstractExcelRegistryParser<DeactivationRegistryRow> {

	private final String[] headColumnNames = new String[]{"Логин сотрудника", "Номер документа"};

    @Override
    protected String[] getHeadColumnNames() {
        return headColumnNames;
    }

    @Override
    protected void parseRow() {
        createRow();
        readLogin();
        readDocumentNumber();
    }

    @Override
    protected String prepareHeadCellNameForChecking(String readColumnName) {
        return readColumnName;
    }

    protected void createRow() {
        DeactivationDocumentDTO document = new DeactivationDocumentDTO();
        row = new DeactivationRegistryRow(document);
    }

    protected void readLogin() {
        try {
            row.getDocument().setLogin(readStringFromCell());
        } catch (Exception ex) {
            row.getErrors().add("Ошибка чтения логина сотрудника : " + ex.getLocalizedMessage());
        }
    }

    protected void readDocumentNumber() {
        try {
            row.getDocument().setDocNumber(readStringFromCell());
        } catch (Exception ex) {
            row.getErrors().add("Ошибка чтения номера документа : " + ex.getLocalizedMessage());
        }
    }

}
