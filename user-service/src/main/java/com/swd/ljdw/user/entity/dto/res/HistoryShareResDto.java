package com.swd.ljdw.user.entity.dto.res;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/2
 */
@Data
@ApiModel("分享列表响应实体")
public class HistoryShareResDto {
    @ApiModelProperty(value = "分享序列号",example = "abc123")
    @ExcelIgnore
    private String shareNO;
    @ApiModelProperty(value = "归属id类型",example = "1")
    @ExcelIgnore
    private Integer fkIdType;
    @ApiModelProperty(value = "归属id",example = "123")
    @ExcelIgnore
    private Long fkId;
    @ApiModelProperty(value = "归属名", example = "user123")
    @ExcelIgnore
    private String ownerName;
    @ApiModelProperty(value = "分享名称",example = "分享轨迹")
    @ExcelProperty(index = 0)
    private String name;
    @ApiModelProperty(value = "IMEI", example = "123456789012345")
    @ExcelProperty(index = 1)
    private String imei;
    @ApiModelProperty(value = "开始时间",example = "2023-04-13T10:00:00Z")
    @ExcelProperty(index = 2)
    private String startTime;
    @ApiModelProperty(value = "结束时间",example = "2023-04-14T10:00:00Z")
    @ExcelProperty(index = 3)
    private String endTime;
    @ApiModelProperty(value = "分享状态",example = "1")
    @ExcelIgnore
    private Integer shareState;
    @ApiModelProperty(value = "是否过期",example = "false")
    @ExcelIgnore
    private Boolean isExpired;
    @ApiModelProperty(value = "是否过期",example = "失效")
    @ExcelProperty(index = 4)
    private String isExpiredStr;
    @ApiModelProperty(value = "创建时间",example = "2023-04-13T10:00:00Z")
    @ExcelProperty(index = 5)
    private String createTime;
    @ApiModelProperty(value = "备注", example = "分享的轨迹信息")
    @ExcelProperty(index = 6)
    private String remark;
    @ApiModelProperty(value = "时区",example = "8")
    @ExcelIgnore
    private Integer timeZone;
    @ApiModelProperty(value = "语言",example = "zh_CN")
    @ExcelIgnore
    private String lang;
    @ApiModelProperty(value = "车辆id",example = "456")
    @ExcelIgnore
    private Long carId;
    @ApiModelProperty(value = "有效期（小时）",example = "24")
    @ExcelIgnore
    private Integer hours;
}
