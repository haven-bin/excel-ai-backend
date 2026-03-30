package com.excel.ai.service;

import com.excel.ai.model.ECommerceData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件处理服务 - 读取Excel/Word文件并转换为数据对象
 */
@Service
public class FileProcessingService {

    /**
     * 处理上传的Excel文件
     */
    public List<ECommerceData> processExcelFile(MultipartFile file) throws IOException {
        List<ECommerceData> dataList = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                ECommerceData data = parseRow(row);
                if (data != null) {
                    dataList.add(data);
                }
            }
        }

        return dataList;
    }

    /**
     * 处理CSV文件
     */
    public List<ECommerceData> processCsvFile(MultipartFile file) throws IOException {
        List<ECommerceData> dataList = new ArrayList<>();

        String content = new String(file.getBytes());
        String[] lines = content.split("\n");

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].trim().isEmpty())
                continue;

            String[] fields = lines[i].split(",");
            ECommerceData data = parseFields(fields);
            if (data != null) {
                dataList.add(data);
            }
        }

        return dataList;
    }

    private ECommerceData parseRow(Row row) {
        try {
            ECommerceData data = new ECommerceData();

            data.setOrderId(getCellStringValue(row, 0));
            data.setUserId(getCellStringValue(row, 1));
            data.setUserName(getCellStringValue(row, 2));
            data.setAmount(getCellBigDecimalValue(row, 3));
            data.setQuantity(getCellIntValue(row, 4));
            data.setProductCategory(getCellStringValue(row, 5));
            data.setProductName(getCellStringValue(row, 6));
            data.setOrderTime(LocalDateTime.now());
            data.setOrderStatus(getCellStringValue(row, 7));
            data.setPaymentMethod(getCellStringValue(row, 8));
            data.setRegion(getCellStringValue(row, 9));
            data.setDiscount(getCellBigDecimalValue(row, 10));
            data.setShippingFee(getCellBigDecimalValue(row, 11));

            return data;
        } catch (Exception e) {
            return null;
        }
    }

    private ECommerceData parseFields(String[] fields) {
        try {
            if (fields.length < 12)
                return null;

            ECommerceData data = new ECommerceData();

            data.setOrderId(fields[0].trim());
            data.setUserId(fields[1].trim());
            data.setUserName(fields[2].trim());
            data.setAmount(new BigDecimal(fields[3].trim()));
            data.setQuantity(Integer.parseInt(fields[4].trim()));
            data.setProductCategory(fields[5].trim());
            data.setProductName(fields[6].trim());
            data.setOrderTime(LocalDateTime.now());
            data.setOrderStatus(fields[7].trim());
            data.setPaymentMethod(fields[8].trim());
            data.setRegion(fields[9].trim());
            data.setDiscount(new BigDecimal(fields[10].trim()));
            data.setShippingFee(new BigDecimal(fields[11].trim()));

            return data;
        } catch (Exception e) {
            return null;
        }
    }

    private String getCellStringValue(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null)
            return "";
        return cell.getStringCellValue();
    }

    private BigDecimal getCellBigDecimalValue(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null)
            return BigDecimal.ZERO;
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        return new BigDecimal(cell.getStringCellValue());
    }

    private Integer getCellIntValue(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null)
            return 0;
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }
        return Integer.parseInt(cell.getStringCellValue());
    }
}
