package com.tfedorov.document_processing_service.excel.parser;

import com.tfedorov.document_processing_service.model.Document;
import com.tfedorov.document_processing_service.web.ActivationRegistryRow;
import org.springframework.stereotype.Component;

@Component
public class ActivationRegistryRowExcelParser extends AbstractExcelRegistryParser<ActivationRegistryRow> {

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
	protected String prepareHeadCellNameForChecking(String readColumnName) {
		return readColumnName;
	}

	@Override
	protected void parseRow() {
		createRow();
		readFio();
		readPassportSeries();
		readPassportNumber();
		readBirthDate();
		readLogin();
		readDocumentNumber();
		readDocumentStartDate();
		readDocumentExpiryDate();
	}
	
	protected void createRow() {
		Document document = new Document();
		document.setIsActive(true);
		row = new ActivationRegistryRow(document);
	}

	protected void readFio() {
		try {
			row.getDocument().setFullName(readStringFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения ФИО : " + ex.getLocalizedMessage());
		}
	}

	protected void readPassportSeries() {
		try {
			row.getDocument().setPassportSeries(readStringFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения cерии паспорта : " + ex.getLocalizedMessage());
		}
	}

	protected void readPassportNumber() {
		try {
			row.getDocument().setPassportNumber(readStringFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения номера паспорта : " + ex.getLocalizedMessage());
		}
	}

	protected void readBirthDate() {
		try {
			row.getDocument().setBirthDate(readDateFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения даты рождения : " + ex.getLocalizedMessage());
		}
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

	protected void readDocumentStartDate() {
		try {
			row.getDocument().setStartDate(readDateFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения даты начала действия документа : " + ex.getLocalizedMessage());
		}
	}

	protected void readDocumentExpiryDate() {
		try {
			row.getDocument().setExpiryDate(readDateFromCell());
		} catch (Exception ex) {
			row.getErrors().add("Ошибка чтения даты завершения действия документа : " + ex.getLocalizedMessage());
		}
	}

}
