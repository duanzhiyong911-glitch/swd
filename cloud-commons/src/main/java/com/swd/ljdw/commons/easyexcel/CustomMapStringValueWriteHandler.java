package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/6/4
 */
public class CustomMapStringValueWriteHandler<T> implements CellWriteHandler {
    private final Integer columnIndex;
    private final Map<T, String> map;

    public CustomMapStringValueWriteHandler(Integer columnIndex, Map<T, String> map) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (MapUtils.isEmpty(map)) {
            throw new IllegalArgumentException("map cannot be empty");
        }
        this.columnIndex = columnIndex;
        this.map = map;
    }

    @Override
    public void afterCellDataConverted(CellWriteHandlerContext context) {
        if (context.getHead()) {
            return;
        }
        WriteCellData<?> writeCellData = CollectionUtils.isNotEmpty(context.getCellDataList()) ? context
                .getCellDataList().get(0) : null;
        if (Objects.equals(columnIndex, context.getColumnIndex()) && Objects.nonNull(writeCellData) && context.getOriginalValue() != null) {
            writeCellData.setType(CellDataTypeEnum.STRING);
            writeCellData.setStringValue(map.get(context.getOriginalValue()));
        }
    }
}
