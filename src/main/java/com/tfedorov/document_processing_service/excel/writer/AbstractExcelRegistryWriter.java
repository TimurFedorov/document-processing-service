package com.tfedorov.document_processing_service.excel.writer;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

import com.tfedorov.document_processing_service.web.AbstractRegistryRow;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

public abstract class AbstractExcelRegistryWriter<T extends AbstractRegistryRow> implements ExcelRegistryWriter<T> {
	
	protected Sheet excelSheet;

	protected Row excelRow;

	protected T row;

	protected int rowNum;

	protected int rowColNum;

	protected short excelCellDateFormat;

	protected abstract String[] getHeadColumnNames();

	protected abstract void writeReportCells();

	protected abstract void writeErrorToCell();

	@Override
	public byte[] writeErrorReport(List<T> badRows) {

		try (Workbook excelBook = new HSSFWorkbook(); ByteArrayOutputStream outStream = new ByteArrayOutputStream(31457280);) {

			excelSheet = excelBook.createSheet("Лист с ошибками");
			excelCellDateFormat = excelSheet.getWorkbook().createDataFormat().getFormat("dd.MM.yyyy");

			rowNum = 0;
			rowColNum = 0;
			
			writeHeadExcelRow(getHeadColumnNames());
			writeExcelRows(badRows);
			
			excelBook.write(outStream);

			return outStream.toByteArray();
		} catch (Exception e) {
			throw new ExcelFileWriterException("Не удалось сформировать файл ошибок", e);
		}

	}

	private void writeExcelRows(List<T> badRows) {
		for (T badRow : badRows){
			rowColNum = 0;
			row = badRow;
			excelRow = excelSheet.createRow(rowNum);
			writeReportCells();
			rowNum++;
		}
	}

	protected void writeHeadExcelRow(String[] headNames) {
		excelRow = excelSheet.createRow(rowNum);
		for (String headName : headNames)
			writeStringToCell(headName);
		writeStringToCell("Ошибки");
		rowNum++;
	}

	protected void writeStringToCell(String cellText) {
		Cell excelCell = excelRow.createCell(rowColNum, CellType.STRING);
		excelCell.setCellValue(cellText);
		rowColNum++;
	}

	protected void writeDateToCell(LocalDate localDate) {
		Cell excelCell = excelRow.createCell(rowColNum, CellType.NUMERIC);
		excelCell.getCellStyle().setDataFormat(excelCellDateFormat);
		excelCell.setCellValue(localDate);
		rowColNum++;
	}
}
