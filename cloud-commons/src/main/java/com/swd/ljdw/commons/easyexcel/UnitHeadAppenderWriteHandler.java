package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/6/3
 */
public class UnitHeadAppenderWriteHandler implements CellWriteHandler {
    private final Integer columnIndex;
    private final String unit;

    private static final String UNIT_PREFIX = "(";
    private static final String UNIT_SUFFIX = ")";

    public UnitHeadAppenderWriteHandler(Integer columnIndex, String unit) {
        if (Objects.isNull(columnIndex) || columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex cannot be null or negative");
        }
        if (StringUtils.isBlank(unit)) {
            throw new IllegalArgumentException("unit cannot be blank");
        }
        this.columnIndex = columnIndex;
        this.unit = unit;
    }

    /**
     * 列头追加单位<br/>
     *
     * {@link com.alibaba.excel.context.WriteContextImpl#addOneRowOfHeadDataToExcel} 可以看出表头创建不走 {@link CellWriteHandler#afterCellDataConverted(WriteSheetHolder, WriteTableHolder, WriteCellData, Cell, Head, Integer, Boolean)}
     *
     * @param writeSheetHolder
     * @param writeTableHolder Nullable.It is null without using table writes.
     * @param cell
     * @param head             Nullable.It is null in the case of fill data and without head.
     * @param relativeRowIndex Nullable.It is null in the case of fill data.
     * @param isHead           It will always be false when fill data.
     */
    @Override
    public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Cell cell,
                                Head head, Integer relativeRowIndex, Boolean isHead) {
        if (!isHead) {
            return;
        }
        if (Objects.isNull(head)) {
            return;
        }
        List<String> headNameList = head.getHeadNameList();
        if (CollectionUtils.isEmpty(headNameList) || headNameList.size() > 1) {
            return;
        }
        if (Objects.equals(columnIndex, head.getColumnIndex())) {
            String headName = headNameList.get(0);
            head.setHeadNameList(Collections.singletonList(headName + UNIT_PREFIX + unit + UNIT_SUFFIX));
        }
    }
}
