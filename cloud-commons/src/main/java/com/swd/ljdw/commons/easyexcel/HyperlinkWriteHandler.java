package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.HyperlinkData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;

import java.util.Objects;

/**
 * @author LSY
 * @since 2025/6/4
 */
public class HyperlinkWriteHandler implements CellWriteHandler {
    private final Integer columnIndex;
    private final String hyperlinkDisplay;
    private final HyperlinkData.HyperlinkType hyperlinkType;

    private static final WriteCellStyle WRITE_CELL_STYLE;

    static {
        WriteFont  writeFont = new WriteFont();
        writeFont.setUnderline(Font.U_SINGLE);
        writeFont.setColor(IndexedColors.BLUE.getIndex());
        WriteCellStyle writeCellStyle = new WriteCellStyle();
        writeCellStyle.setWriteFont(writeFont);
        WRITE_CELL_STYLE = writeCellStyle;
    }


    public HyperlinkWriteHandler(Integer columnIndex, String hyperlinkDisplay, HyperlinkData.HyperlinkType hyperlinkType) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (Objects.isNull(hyperlinkType)) {
            throw new IllegalArgumentException("hyperlinkType cannot be null");
        }
        this.columnIndex = columnIndex;
        this.hyperlinkDisplay = hyperlinkDisplay;
        this.hyperlinkType = hyperlinkType;
    }

    @Override
    public void afterCellDataConverted(CellWriteHandlerContext context) {
        if (context.getHead()) {
            return;
        }
        WriteCellData<?> writeCellData = CollectionUtils.isNotEmpty(context.getCellDataList()) ? context
                .getCellDataList().get(0) : null;
        if (Objects.equals(columnIndex, context.getColumnIndex()) && Objects.nonNull(writeCellData) && Objects.equals(writeCellData.getType(), CellDataTypeEnum.STRING)) {
            HyperlinkData hyperlinkData = new HyperlinkData();
            hyperlinkData.setAddress((String) context.getOriginalValue());
            hyperlinkData.setHyperlinkType(hyperlinkType);
            writeCellData.setHyperlinkData(hyperlinkData);
            writeCellData.setWriteCellStyle(WRITE_CELL_STYLE);
            if (StringUtils.isNotBlank(hyperlinkDisplay)) {
                writeCellData.setStringValue(hyperlinkDisplay);
            }
        }
    }
}
