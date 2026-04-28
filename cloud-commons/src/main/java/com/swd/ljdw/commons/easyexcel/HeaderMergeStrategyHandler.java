package com.swd.ljdw.commons.easyexcel;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.write.merge.AbstractMergeStrategy;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/3/24
 */
public class HeaderMergeStrategyHandler extends AbstractMergeStrategy {

    private final List<String> headers;

    public HeaderMergeStrategyHandler(List<List<String>> headers) {
        this.headers = headers.stream().flatMap(Collection::stream).collect(Collectors.toList());
    }

    @Override
    protected void merge(Sheet sheet, Cell cell, Head head, Integer relativeRowIndex) {
        // 只在表头行（第一行）进行合并
        if (cell.getRowIndex() != 0) {
            return;
        }

        // 获取当前单元格的值
        String currentValue = headers.get(cell.getColumnIndex());

        // 查找相同值的单元格范围
        int startCol = cell.getColumnIndex();
        int endCol = startCol;

        // 向右查找相同值的单元格
        for (int i = cell.getColumnIndex() + 1; i < headers.size(); i++) {
            if (headers.get(i).equals(currentValue)) {
                endCol = i;
            } else {
                break;
            }
        }

        // 如果存在需要合并的单元格
        if (startCol < endCol) {
            // 合并单元格
            sheet.addMergedRegion(new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), startCol, endCol));
        }
    }

}
