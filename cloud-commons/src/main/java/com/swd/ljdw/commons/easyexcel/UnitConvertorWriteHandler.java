package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * @author LSY
 * @since 2025/6/4
 */
public class UnitConvertorWriteHandler implements CellWriteHandler {
    private final Integer columnIndex;
    private final UnaryOperator<BigDecimal> unitConvertor;

    public UnitConvertorWriteHandler(Integer columnIndex, UnaryOperator<BigDecimal> unitConvertor) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (Objects.isNull(unitConvertor)) {
            throw new IllegalArgumentException("unitConvertor cannot be null");
        }
        this.columnIndex = columnIndex;
        this.unitConvertor = unitConvertor;
    }

    @Override
    public void afterCellDataConverted(CellWriteHandlerContext context) {
        if (context.getHead()) {
            return;
        }
        WriteCellData<?> writeCellData = CollectionUtils.isNotEmpty(context.getCellDataList()) ? context
                .getCellDataList().get(0) : null;
        if (Objects.equals(columnIndex, context.getColumnIndex()) && Objects.nonNull(writeCellData) && Objects.equals(writeCellData.getType(), CellDataTypeEnum.NUMBER)) {
            writeCellData.setNumberValue(unitConvertor.apply(writeCellData.getNumberValue()));
        }
    }
}
