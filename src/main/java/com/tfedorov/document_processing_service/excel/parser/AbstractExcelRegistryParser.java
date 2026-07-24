package com.tfedorov.document_processing_service.excel.parser;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;

import com.tfedorov.document_processing_service.web.AbstractRegistryRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public abstract class AbstractExcelRegistryParser<T extends AbstractRegistryRow> implements ExcelRegistryParser<T> {

	protected int rowNumber;

	protected int colNumber;

	protected Row excelRow;

	protected Cell excelCell;

	protected T row;

	protected DataFormatter excelDataFormatter = new DataFormatter();

	protected DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

	protected abstract String[] getHeadColumnNames();

	protected abstract String prepareHeadCellNameForChecking(String readColumnName);

	protected abstract void parseRow();

	@Override
	public List<T> parse(InputStream inputStream) {

		Workbook excelWorkbook = null;
		try {
			excelWorkbook = WorkbookFactory.create(inputStream);
			checkExcelWorkbookStructure(excelWorkbook);

			Sheet excelSheet = excelWorkbook.getSheetAt(0);
			checkExcelSheetStructure(excelSheet);

			rowNumber = 0;
			colNumber = 0;
			excelRow = excelSheet.getRow(rowNumber);
			checkHeadRow();

			rowNumber++;

			return parseRows(excelSheet);

		} catch (IOException ex) {
			throw new ExcelFileParserException("Ошибка открытия excel файла", ex);
		} finally {
			try {
				if (excelWorkbook != null)
					excelWorkbook.close();
				if (inputStream != null)
					inputStream.close();
			} catch (Exception ex) {
				throw new ExcelFileParserException("Ошибка освобождения ресурсов excel  файла", ex);
			}
		}
	}

	protected void checkExcelWorkbookStructure(Workbook excelWorkbook) {
		if (excelWorkbook.getNumberOfSheets() < 1)
			throw new ExcelFileParserException("В книге excel файла должен быть хоть один лист");
	}

	protected void checkExcelSheetStructure(Sheet excelSheet) {
		if (excelSheet.getPhysicalNumberOfRows() < 2)
			throw new ExcelFileParserException("В первом листе должно быть минимум 2 строки(заголовок и данные)");
	}

	protected void checkHeadRow() {
		String[] expectedHeadColumnNames = getHeadColumnNames();
		int headRowColumnsAmount = excelRow.getPhysicalNumberOfCells();
		if ((headRowColumnsAmount != expectedHeadColumnNames.length)
				&& (headRowColumnsAmount != (expectedHeadColumnNames.length + 1)))
			throw new ExcelFileParserException("Количество ожидаемых колонок не совпадает с количеством колонок в файле.");
		for (String headColumnName : expectedHeadColumnNames) {
			String readColumnName = null;
			try {
				readColumnName = readStringFromCell();
			} catch (Exception ex) {
				throw new ExcelFileParserException("Ошибка чтения строки заголовка" + ex);
			}
			if (readColumnName == null || readColumnName.isEmpty())
				throw new ExcelFileParserException("Не указано имя заголовка в колонке:" + colNumber);
			readColumnName = readColumnName.trim().toUpperCase();
			readColumnName = prepareHeadCellNameForChecking(readColumnName);
			if (!readColumnName.toUpperCase().startsWith(headColumnName.toUpperCase()))
				throw new ExcelFileParserException(String.format("Ожидается %s вместо колонки %s.Проверьте, загружаете ли вы правильный проект.",headColumnName, readColumnName));
		}
	}

	protected List<T> parseRows(Sheet excelSheet) {
		int expectedColsAmount = getHeadColumnNames().length;
		List<T> records = new LinkedList<>();
		for (rowNumber = 1; rowNumber <= excelSheet.getLastRowNum(); rowNumber++) {
			excelRow = excelSheet.getRow(rowNumber);
			if (excelRow == null)
				continue;
			colNumber = 0;
			int rowColumnsAmount = (excelRow.getLastCellNum() > excelRow.getPhysicalNumberOfCells())
					? excelRow.getLastCellNum()
					: excelRow.getPhysicalNumberOfCells();
			if (rowColumnsAmount < (expectedColsAmount / 2))
				continue;
			parseRow();
			records.add(row);
		}
		return records;
	}

	protected String readStringFromCell() throws Exception {
		excelCell = excelRow.getCell(colNumber);
		colNumber++;
		if (excelCell == null)
			return null;
		return excelDataFormatter.formatCellValue(excelCell).trim();
	}

	protected LocalDate readDateFromCell() throws Exception {
		excelCell = excelRow.getCell(colNumber);
		colNumber++;
		if (excelCell == null)
			return null;
		if (excelCell.getCellType() != CellType.NUMERIC) {
			String cellStringValue = excelDataFormatter.formatCellValue(excelCell).trim();
			return LocalDate.parse(cellStringValue, dateFormatter);
		} else
			return LocalDate.ofInstant(excelCell.getDateCellValue().toInstant(), ZoneId.of("Europe/Moscow"));
	}
}
