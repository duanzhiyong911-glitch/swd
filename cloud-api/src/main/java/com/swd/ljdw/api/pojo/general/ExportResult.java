package com.swd.ljdw.api.pojo.general;

import lombok.Data;

import java.util.List;

/**
 * @Description OpenApiExportResult
 * @Author wangyi
 * @Date 2025-02-19
 */
@Data
public class ExportResult {
    /** 导出结果集 */
    private List<List<String>> result;
    /** 导出结果集 */
    private List<String[]> resultArray;
    /** 导出表头 */
    private String tableHeaders;
    
    public ExportResult(List<List<String>> result, String tableHeaders) {
        this.result = result;
        this.tableHeaders = tableHeaders;
    }
    
    public ExportResult(String tableHeaders, List<String[]> resultArray) {
        this.resultArray = resultArray;
        this.tableHeaders = tableHeaders;
    }
    
    public ExportResult() {
    }
}
