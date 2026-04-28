package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author LSY
 * @since 2025/7/8
 */
public class DefaultStringValueWriteHandler implements CellWriteHandler {
    private final Integer columnIndex;
    private final String defaultValue;

    public DefaultStringValueWriteHandler(Integer columnIndex, String defaultValue) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (StringUtils.isBlank(defaultValue)) {
            throw new IllegalArgumentException("defaultValue cannot be blank");
        }
        this.columnIndex = columnIndex;
        this.defaultValue = defaultValue;
    }

    @Override
    public void afterCellDataConverted(CellWriteHandlerContext context) {
        if (context.getHead()) {
            return;
        }
        WriteCellData<?> writeCellData = CollectionUtils.isNotEmpty(context.getCellDataList()) ? context
                .getCellDataList().get(0) : null;
        if (Objects.equals(columnIndex, context.getColumnIndex())
                && Objects.nonNull(writeCellData)
                && Objects.equals(CellDataTypeEnum.EMPTY, writeCellData.getType())) {
            writeCellData.setType(CellDataTypeEnum.STRING);
            writeCellData.setStringValue(defaultValue);
        }
    }
}
