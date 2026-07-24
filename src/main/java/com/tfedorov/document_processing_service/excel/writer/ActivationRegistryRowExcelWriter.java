package com.tfedorov.document_processing_service.excel.writer;

import org.springframework.stereotype.Component;

import com.tfedorov.document_processing_service.web.ActivationRegistryRow;

@Component
public class ActivationRegistryRowExcelWriter extends AbstractExcelRegistryWriter<ActivationRegistryRow> {
	
	private final String[] headColumnNames = new String[] {
			"ФИО", 
			"Серия паспорта", 
			"Номер паспорта", 
			"Дата рождения", 
			"Логин сотрудника",
			"Номер документа",
			"Дата начала действия документа",
			"Дата завершения действия документа"
			};
	
	@Override
	protected String[] getHeadColumnNames() {
		return headColumnNames;
	}

	@Override
	protected void writeReportCells() {
		writeFioToCell();
		writePassportSeriesToCell();
		writePassportNumberToCell();
		writeBirthDateToCell();
		writeLoginToCell();
		writeDocumentNumberToCell();
		writeDocumentStartDateToCell();
		writeDocumentExpiryDateToCell();
		writeErrorToCell();
	}

	protected void writeFioToCell() {
		writeStringToCell(row.getDocument().getFullName());
	}
	
	private void writePassportSeriesToCell() {
		writeStringToCell(row.getDocument().getPassportSeries());
	}
	
	private void writePassportNumberToCell() {
		writeStringToCell(row.getDocument().getPassportNumber());
	}
	
	protected void writeBirthDateToCell() {
		writeDateToCell(row.getDocument().getBirthDate());
	}
	
	private void writeDocumentNumberToCell() {
		writeStringToCell(row.getDocument().getDocNumber());
	}
	
	private void writeLoginToCell() {
		writeStringToCell(row.getDocument().getLogin());
	}
	
	private void writeDocumentStartDateToCell() {
		writeDateToCell(row.getDocument().getStartDate());
	}
	
	private void writeDocumentExpiryDateToCell() {
		writeDateToCell(row.getDocument().getExpiryDate());
	}
	
	@Override
	protected void writeErrorToCell() {
		writeStringToCell(row.getErrors().toString());
	}

}
