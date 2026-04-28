package com.swd.ljdw.api.pojo.user.enterprise;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/17
 */
@Data
public class EnterpriseInfoExportVo {
    @ExcelProperty(index = 0)
    private String immediateSuperior;
    @ExcelProperty(index = 1)
    private String entName;
    @ExcelProperty(index = 2)
    private String userName;
    @ExcelProperty(index = 3)
    private String entTypeStr;
    @ExcelProperty(index = 4)
    private Integer deviceCount = 0;
    @ExcelProperty(index = 5)
    private String linkMan;
    @ExcelProperty(index = 6)
    private String phone;
    @ExcelProperty(index = 7)
    private String createTime;
    @ExcelProperty(index = 8)
    private String statusStr;
}
