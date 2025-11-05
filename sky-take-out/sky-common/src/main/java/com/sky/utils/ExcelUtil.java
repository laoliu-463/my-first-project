package com.sky.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel工具类
 * 用于读取和写入Excel文件，支持读取Excel数据并转换为Map列表
 * 
 * @author sky
 * @since 2024-01-01
 */
@Slf4j
public class ExcelUtil {

    /**
     * 读取Excel文件，返回数据列表
     * 将Excel文件中的每一行数据转换为Map，key为列标题，value为单元格值
     * 
     * @param inputStream Excel文件输入流
     * @param headerRowIndex 表头行索引（从0开始），用于确定列标题
     * @param startRowIndex 数据开始行索引（从0开始），从此行开始读取数据
     * @return List<Map<String, String>> 每行数据以Map形式返回，key为列标题，value为单元格值
     * @throws IOException 文件读取失败时抛出异常
     */
    public static List<Map<String, String>> readExcel(InputStream inputStream, int headerRowIndex, int startRowIndex) throws IOException {
        List<Map<String, String>> result = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 读取表头
            Row headerRow = sheet.getRow(headerRowIndex);
            if (headerRow == null) {
                log.error("Excel文件表头行不存在");
                return result;
            }
            
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValue(cell));
            }
            
            // 读取数据行
            int lastRowNum = sheet.getLastRowNum();
            for (int i = startRowIndex; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                
                Map<String, String> rowData = new HashMap<>();
                boolean hasData = false;
                
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    String value = getCellValue(cell);
                    if (value != null && !value.trim().isEmpty()) {
                        hasData = true;
                    }
                    rowData.put(headers.get(j), value);
                }
                
                // 只添加非空行
                if (hasData) {
                    result.add(rowData);
                }
            }
        }
        
        log.info("成功读取Excel文件，共{}行数据", result.size());
        return result;
    }

    /**
     * 获取单元格的值（统一转换为字符串）
     * 支持多种单元格类型：字符串、数字、日期、布尔值、公式等
     * 
     * @param cell 单元格对象
     * @return String 单元格值的字符串形式，如果单元格为空则返回空字符串
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        int cellType = cell.getCellType();
        
        if (cellType == Cell.CELL_TYPE_STRING) {
            return cell.getStringCellValue().trim();
        } else if (cellType == Cell.CELL_TYPE_NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return cell.getDateCellValue().toString();
            } else {
                // 使用DecimalFormat避免科学计数法
                DecimalFormat df = new DecimalFormat("0.##");
                return df.format(cell.getNumericCellValue());
            }
        } else if (cellType == Cell.CELL_TYPE_BOOLEAN) {
            return String.valueOf(cell.getBooleanCellValue());
        } else if (cellType == Cell.CELL_TYPE_FORMULA) {
            try {
                return cell.getStringCellValue();
            } catch (Exception e) {
                return String.valueOf(cell.getNumericCellValue());
            }
        } else if (cellType == Cell.CELL_TYPE_BLANK) {
            return "";
        } else {
            return "";
        }
    }

    /**
     * 将字符串转换为BigDecimal
     * 用于Excel中读取的数值字符串转换为BigDecimal类型
     * 
     * @param value 字符串值
     * @return BigDecimal 转换后的BigDecimal值，如果转换失败或为空则返回BigDecimal.ZERO
     */
    public static BigDecimal toBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            log.error("数值转换失败: {}", value);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 将字符串转换为Integer
     * 用于Excel中读取的数值字符串转换为Integer类型
     * 
     * @param value 字符串值
     * @return Integer 转换后的Integer值，如果转换失败或为空则返回0
     */
    public static Integer toInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.error("整数转换失败: {}", value);
            return 0;
        }
    }
}

