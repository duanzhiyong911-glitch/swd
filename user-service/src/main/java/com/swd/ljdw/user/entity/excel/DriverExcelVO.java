package com.swd.ljdw.user.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @ClassName : DriverExcelVO
 * @Description : 批导driver 模版
 * @Author : huangzhaokun
 * @Date: 2023/11/17  9:34
 */

@Data
public class DriverExcelVO {

    @ExcelProperty(value = "司机名称", index = 0)
    private String driverName;

    @ExcelProperty(value = "司机卡号", index = 1)
    private String cardNumber;

    @ExcelProperty(value = "联系电话", index = 2)
    private String phone;

    @ExcelProperty(value = "邮箱", index = 3)
    private String email;

    @ExcelProperty(value = "身份证号", index = 4)
    private String idCard;

    @ExcelProperty(value = "员工号", index = 5)
    private String employeeNumber;

    @ExcelProperty(value = "团队", index = 6)
    private String groupName;

    @ExcelProperty(value = "地区", index = 7)
    private String region;

    @ExcelProperty(value = "库存仓", index = 8)
    private String hub;

    @ExcelProperty(value = "备注", index = 9)
    private String remark;
}
