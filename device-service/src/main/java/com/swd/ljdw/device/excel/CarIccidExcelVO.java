package com.swd.ljdw.device.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @ClassName : DriverExcelVO
 * @Description : 批导imei 关联iccid
 * @Author : huangzhaokun
 * @Date: 2023/11/17  9:34
 */

@Data
public class CarIccidExcelVO {

    @ExcelProperty(value = "IMEI", index = 0)
    private String imei;

    @ExcelProperty(value = "ICCID", index = 1)
    private String iccid;

    @ExcelProperty(value = "关联情况", index = 2)
    private String res;
}
