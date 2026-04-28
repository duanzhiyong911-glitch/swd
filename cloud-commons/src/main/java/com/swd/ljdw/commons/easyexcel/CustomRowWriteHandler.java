package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;

/**
 * @Description CustomHeadStyleStrategy
 * @Author wangyi
 * @Date 2024-08-28
 */
public class CustomRowWriteHandler implements RowWriteHandler {
    
    public static final short TITLE_FONT_SIZE = 14;
    public static final short CONTENT_FONT_SIZE = 12;
    public static final float ROW_HEIGHT = 20;
    public static final int AUTO_COLUMN_WIDTH_SCALE = 256 + TITLE_FONT_SIZE * 5;
    public static final int MAX_COLUMN_WIDTH = 256 * 255;
    public static final String DEFAULT_FONT_NAME = "Arial";
    
    private CellStyle centerStyle;
    
    private CellStyle leftStyle;
    
    private CellStyle defaultStyle;
    
    /**
     * Called before create the row
     *
     * @param writeSheetHolder
     * @param writeTableHolder Nullable.It is null without using table writes.
     * @param rowIndex
     * @param relativeRowIndex Nullable.It is null in the case of fill data.
     * @param isHead           Nullable.It is null in the case of fill data.
     */
    @Override
    public void beforeRowCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Integer rowIndex, Integer relativeRowIndex, Boolean isHead) {
        // LogUtil.debug("开始创建行");
    }
    
    /**
     * Called after the row is created
     *
     * @param writeSheetHolder
     * @param writeTableHolder Nullable.It is null without using table writes.
     * @param row
     * @param relativeRowIndex Nullable.It is null in the case of fill data.
     * @param isHead           Nullable.It is null in the case of fill data.
     */
    @Override
    public void afterRowCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Row row, Integer relativeRowIndex, Boolean isHead) {
        // LogUtil.debug("创建行成功");
    }
    
    /**
     * Called after all operations on the row have been completed.This method is not called when fill the data.
     *
     * @param writeSheetHolder
     * @param writeTableHolder Nullable.It is null without using table writes.
     * @param row
     * @param relativeRowIndex Nullable.It is null in the case of fill data.
     * @param isHead           Nullable.It is null in the case of fill data.
     */
    @Override
    public void afterRowDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Row row, Integer relativeRowIndex, Boolean isHead) {
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = sheet.getWorkbook();
        row.setHeightInPoints(ROW_HEIGHT);
        
        // 对表头单独设置格式
        if (Boolean.TRUE.equals(isHead)) {
            // 创建样式
            if (centerStyle == null) {
                centerStyle = this.createStyle(TITLE_FONT_SIZE, workbook, HorizontalAlignment.CENTER, true);
            }
            if (leftStyle == null) {
                leftStyle = this.createStyle(TITLE_FONT_SIZE, workbook, HorizontalAlignment.LEFT, true);
            }
            int totalHeadRows = writeSheetHolder.getExcelWriteHeadProperty().getHeadMap().get(0).getHeadNameList().size();
            
            // 根据行索引应用样式
            CellStyle styleToApply = (relativeRowIndex == 0 || relativeRowIndex == totalHeadRows - 1) ? centerStyle : leftStyle;
            for (Cell cell : row) {
                if (relativeRowIndex == totalHeadRows - 1) {
                    setColumeWidth(cell, sheet);
                }
                cell.setCellStyle(styleToApply);
            }
        } else {
            // 创建样式
            if (defaultStyle == null) {
                defaultStyle = this.createStyle(CONTENT_FONT_SIZE, workbook, HorizontalAlignment.CENTER, false);
            }
            for (Cell cell : row) {
                setColumeWidth(cell, sheet);
                cell.setCellStyle(defaultStyle);
            }
        }
    }
    
    private void setColumeWidth(Cell cell, Sheet sheet) {
        // 当前列宽
        int columnWidth = sheet.getColumnWidth(cell.getColumnIndex()) / 256;
        // 当前单元格内容的字符长度
        int length = cell.getStringCellValue().getBytes().length;
        if (length > columnWidth) {
            // 设置列宽
            sheet.setColumnWidth(cell.getColumnIndex(), Math.min(length * AUTO_COLUMN_WIDTH_SCALE, MAX_COLUMN_WIDTH));
        }
    }
    
    private CellStyle createStyle(short fontSize, Workbook workbook, HorizontalAlignment method, boolean isColorful) {
        // 创建字体并设置大小
        Font font = workbook.createFont();
        font.setFontName(DEFAULT_FONT_NAME);
        font.setFontHeightInPoints(fontSize);
        
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        
        // 设置填充颜色和模式
        if (isColorful) {
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        
        // 设置边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        
        // 设置边框颜色
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        
        // 设置对齐方式
        style.setAlignment(method);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        // 设置自动换行
        style.setWrapText(true);
        return style;
    }
}
