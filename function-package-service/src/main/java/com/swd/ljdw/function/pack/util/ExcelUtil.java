package com.swd.ljdw.function.pack.util;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ExcelUtil {

    private final static List<String> EXCEL_EXTENSION_NAME_LIST = Arrays.asList("xls", "xlsx", "csv", "XLS", "XLSX", "CSV");

    public static boolean isExcelFile(String fileName){
        String extension = fileName.substring(fileName.lastIndexOf(".")+1);
        return EXCEL_EXTENSION_NAME_LIST.contains(extension);
    }


    public static List<String> readExcel(MultipartFile file){

        Workbook workbook =  createWorkbook(file);
        if(workbook == null){
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }

        List<String> result = new ArrayList<>();

        Sheet sheet = workbook.getSheetAt(0);
        int rowNum = sheet.getPhysicalNumberOfRows();
        int cellNum = 0;
        Row row;
        Cell cell;
        List<String> rowList = new ArrayList<>();
        for (int i = 0; i < rowNum; i++) {
            row = sheet.getRow(i);
            if(row == null){
                continue;
            }
            if(i == 0){
                cellNum = row.getPhysicalNumberOfCells();
            }
            for (int j = 0; j < cellNum; j++) {
                cell = row.getCell(j);
                if(cell == null){
                    rowList.add(StrUtil.EMPTY);
                    continue;
                }
                if(Objects.equals(CellType.NUMERIC, cell.getCellType())){
                    // 将科学计数法转为String
                    rowList.add(new BigDecimal(cell.getNumericCellValue()).toPlainString());
                    continue;
                }
                rowList.add(cell.getStringCellValue() == null ? StrUtil.EMPTY : cell.getStringCellValue().trim());
            }
            result.add(rowList.stream().collect(Collectors.joining(",")));
            rowList.clear();
        }

        return result;

    }

    private static Workbook createWorkbook(MultipartFile file){
        String fileName = file.getOriginalFilename();
        //得到文件后缀
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        try {
            if(".xls".equals(suffix)){
                System.out.println("文件类型是.xls");
                return new HSSFWorkbook(file.getInputStream());
            }
            if(".xlsx".equals(suffix)){
                System.out.println("文件类型是.xlsx");
                return new XSSFWorkbook(file.getInputStream());
            }
            return null;

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

}
