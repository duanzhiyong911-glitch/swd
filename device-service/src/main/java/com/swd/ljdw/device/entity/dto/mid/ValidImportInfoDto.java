package com.swd.ljdw.device.entity.dto.mid;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/12
 */
@Data
public class ValidImportInfoDto {
    @ExcelProperty(index = 0)
    private String imei;
    @ExcelProperty(index = 1)
    private String iccid;
}
