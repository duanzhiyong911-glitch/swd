package com.swd.ljdw.device.entity.dto.mid;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/3/29
 */
@Data
public class CarMaintenanceExportDto {
    @ExcelProperty(index = 0)
    private String machineName;
    @ExcelProperty(index = 1)
    private String owner;
    @ExcelProperty(index = 2)
    private String imei;
    @ExcelProperty(index = 3)
    private BigDecimal nextMileages;
    @ExcelProperty(index = 4)
    private String nextTime;
    @ExcelProperty(index = 5)
    private BigDecimal mileages;
    @ExcelProperty(index = 6)
    private String updateTime;
    @ExcelProperty(index = 7)
    private String createTime;
}
