package com.tfedorov.document_processing_service.parser;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;

import com.tfedorov.document_processing_service.excel.parser.ActivationRegistryRowExcelParser;
import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.tfedorov.document_processing_service.web.ActivationRegistryRow;

@SpringBootTest(classes = ActivationRegistryRowExcelParser.class)
public class ActivationRegistryRowExcelParserTest {

	@Autowired
	private ActivationRegistryRowExcelParser parser;

	@Test
	public void parseFileValidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "validActiveRegistry.xlsx";
		File excelFile = new File(path, fileName);

		List<ActivationRegistryRow> rows = parser.parse(new FileInputStream(excelFile));
		Assertions.assertEquals(1, rows.size());

		ActivationRegistryRow validRow = rows.get(0);
		
		Assertions.assertEquals("Иванов Иван Иванович", validRow.getDocument().getFullName());
		Assertions.assertEquals("1234", validRow.getDocument().getPassportSeries());
		Assertions.assertEquals("123456", validRow.getDocument().getPassportNumber());
		Assertions.assertEquals(LocalDate.of(1980, 6, 1), validRow.getDocument().getBirthDate());
		Assertions.assertEquals("lg123456", validRow.getDocument().getLogin());
		Assertions.assertEquals("DT123456", validRow.getDocument().getDocNumber());
		Assertions.assertTrue(validRow.getDocument().getIsActive());
		Assertions.assertNotNull(validRow.getDocument().getStartDate());
		Assertions.assertNotNull(validRow.getDocument().getExpiryDate());
	}

	@Test
	public void parseEmptyRowFileValidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "emptyRowActiveRegistry.xlsx";
		File excelFile = new File(path, fileName);

		List<ActivationRegistryRow> rows = parser.parse(new FileInputStream(excelFile));
		Assertions.assertEquals(1, rows.size());

		ActivationRegistryRow row = rows.get(0);
		Assertions.assertTrue(isStringNullOrBlank(row.getDocument().getPassportSeries()));
		Assertions.assertTrue(isStringNullOrBlank(row.getDocument().getPassportNumber()));
		Assertions.assertTrue(isStringNullOrBlank(row.getDocument().getFullName()));
		Assertions.assertTrue(isStringNullOrBlank(row.getDocument().getDocNumber()));
		Assertions.assertTrue(isStringNullOrBlank(row.getDocument().getLogin()));
	}

	private boolean isStringNullOrBlank(String string) {
		return (string == null || string.isBlank());
	}

	@Test
	public void parseEmptyBookFileInvalidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "emptyBook.xlsx";
		File excelFile = new File(path, fileName);

		Exception exception = assertThrows(ExcelFileParserException.class,
				() -> parser.parse(new FileInputStream(excelFile)));

		Assertions.assertEquals("В первом листе должно быть минимум 2 строки(заголовок и данные)",
				exception.getMessage());
	}

	@Test
	public void parseNotEnoughColumnsFileInvalidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "invalidColumnQuantityRegistry.xlsx";
		File excelFile = new File(path, fileName);

		Exception exception = assertThrows(ExcelFileParserException.class,
				() -> parser.parse(new FileInputStream(excelFile)));

		Assertions.assertEquals("Количество ожидаемых колонок не совпадает с количеством колонок в файле.",
				exception.getMessage());
	}

	@Test
	public void parseWrongColumnNameFileInvalidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "invalidColumnNameRegistry.xlsx";
		File excelFile = new File(path, fileName);

		Exception exception = assertThrows(ExcelFileParserException.class,
				() -> parser.parse(new FileInputStream(excelFile)));

		Assertions.assertTrue(exception.getMessage().startsWith("Ожидается "));
	}

}
