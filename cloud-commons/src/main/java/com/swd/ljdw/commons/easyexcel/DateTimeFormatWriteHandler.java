package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/6/5
 */
@Slf4j
public class DateTimeFormatWriteHandler implements CellWriteHandler {
    private final Integer columnIndex;
    private final DateTimeFormatter originalDateTimeFormatter;
    private final DateTimeFormatter targetDateTimeFormatter;

    public DateTimeFormatWriteHandler(Integer columnIndex, DateTimeFormatter originalDateTimeFormatter, DateTimeFormatter targetDateTimeFormatter) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (Objects.isNull(originalDateTimeFormatter)) {
            throw new IllegalArgumentException("originalDateTimeFormatter cannot be null");
        }
        if (Objects.isNull(targetDateTimeFormatter)) {
            throw new IllegalArgumentException("targetDateTimeFormatter cannot be null");
        }
        this.columnIndex = columnIndex;
        this.originalDateTimeFormatter = originalDateTimeFormatter;
        this.targetDateTimeFormatter = targetDateTimeFormatter;
    }

    @Override
    public void afterCellDataConverted(CellWriteHandlerContext context) {
        if (context.getHead()) {
            return;
        }
        WriteCellData<?> writeCellData = CollectionUtils.isNotEmpty(context.getCellDataList()) ? context
                .getCellDataList().get(0) : null;
        Object originalValue = context.getOriginalValue();
        Object targetValue = originalValue;
        if (Objects.equals(columnIndex, context.getColumnIndex()) && Objects.nonNull(writeCellData) && originalValue != null) {
            try {
                if (targetValue instanceof String) {
                    targetValue = originalDateTimeFormatter.parse((String) originalValue);
                    targetValue = targetDateTimeFormatter.format((TemporalAccessor) targetValue);
                    writeCellData.setStringValue((String) targetValue);
                }
            } catch (Exception e) {
                log.debug("DateTimeFormatWriteHandler error, originalValue {}, targetValue {}", originalValue, targetValue, e);
            }
        }
    }
}
