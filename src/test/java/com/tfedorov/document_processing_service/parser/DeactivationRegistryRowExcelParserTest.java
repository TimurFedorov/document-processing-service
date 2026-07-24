package com.tfedorov.document_processing_service.parser;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

import com.tfedorov.document_processing_service.excel.parser.DeactivationRegistryRowExcelParser;
import com.tfedorov.document_processing_service.excel.parser.ExcelFileParserException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.tfedorov.document_processing_service.web.DeactivationRegistryRow;

@SpringBootTest(classes = DeactivationRegistryRowExcelParser.class)
public class DeactivationRegistryRowExcelParserTest {

	@Autowired
	private DeactivationRegistryRowExcelParser parser;

	@Test
	public void parseFileValidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "validDeactiveRegistry.xlsx";
		File excelFile = new File(path, fileName);

		List<DeactivationRegistryRow> rows = parser.parse(new FileInputStream(excelFile));
		Assertions.assertEquals(1, rows.size());

		DeactivationRegistryRow validRow = rows.get(0);

		Assertions.assertEquals("lg123456", validRow.getDocument().getLogin());
		Assertions.assertEquals("DT123456", validRow.getDocument().getDocNumber());
	}

	@Test
	public void parseTooManyColumnsFileInvalidTest() throws FileNotFoundException {
		String path = "./src/test/resources/excel";
		String fileName = "invalidColumnQuantityRegistry.xlsx";
		File excelFile = new File(path, fileName);

		Exception exception = assertThrows(ExcelFileParserException.class,
				() -> parser.parse(new FileInputStream(excelFile)));

		Assertions.assertEquals("Количество ожидаемых колонок не совпадает с количеством колонок в файле.",
				exception.getMessage());
	}

}
