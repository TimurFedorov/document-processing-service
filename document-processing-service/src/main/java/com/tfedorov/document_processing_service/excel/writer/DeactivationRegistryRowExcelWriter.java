package com.tfedorov.document_processing_service.excel.writer;

import org.springframework.stereotype.Component;

import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;

@Component
public class DeactivationRegistryRowExcelWriter extends AbstractExcelRegistryWriter<DeactivationRegistryRow> {

	private final String[] headColumnNames = new String[] { "Логин сотрудника", "Номер документа" };

	@Override
	protected String[] getHeadColumnNames() {
		return headColumnNames;
	}

	@Override
	protected void writeReportCells() {
		writeLoginToCell();
		writeDocumentNumberToCell();
		writeErrorToCell();
	}

	private void writeDocumentNumberToCell() {
		writeStringToCell(row.getDocument().getDocNumber());
	}

	private void writeLoginToCell() {
		writeStringToCell(row.getDocument().getLogin());
	}

	@Override
	protected void writeErrorToCell() {
		writeStringToCell(row.getErrors().toString());
	}

}
