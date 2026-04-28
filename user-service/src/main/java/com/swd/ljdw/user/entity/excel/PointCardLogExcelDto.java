package com.swd.ljdw.user.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PointCardLogExcelDto {
    /** 点卡类型 */
    @ExcelProperty(index = 0)
    private String pointCardType;
    /** 操作类型 */
    @ExcelProperty(index = 1)
    private String operaType;
    /** 操作成员名称 */
    @ExcelProperty(index = 2)
    private String operaEmployeeName;
    /** 目标客户名称 */
    @ExcelProperty(index = 3)
    private String targetEntName;
    /** 订单号 */
    @ExcelProperty(index = 4)
    private String busTradeNo;
    /** 目标设备 */
    @ExcelProperty(index = 5)
    private String imei;
    /** 收支类型 */
    @ExcelProperty(index = 6)
    private String type;
    /** 变更点卡数量 */
    @ExcelProperty(index = 7)
    private String changePointCardCount;
    /** 新点卡数量 */
    @ExcelProperty(index = 8)
    private String newPointCardCount;
    /** 创建时间 */
    @ExcelProperty(index = 9)
    private String createTime;
    /** 备注 */
    @ExcelProperty(index = 10)
    private String remark;
}
