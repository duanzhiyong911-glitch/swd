package com.swd.ljdw.user.entity.dto.res.employee;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/2/20
 */
@Data
@ApiModel("成员基础实体")
public class EmployeeBriefResDto {
    @ApiModelProperty("成员id")
    @JsonSerialize(using = ToStringSerializer.class)
    @ExcelIgnore
    private Long employeeId;
    @ApiModelProperty("姓名")
    @ExcelProperty(index = 0)
    private String nickName;
    @ApiModelProperty("角色名称")
    @ExcelProperty(index = 1)
    private String roleName;
    @ApiModelProperty("角色名称翻译码")
    @ExcelIgnore
    private Integer roleNameTranscode;
    @ApiModelProperty("账号")
    @ExcelProperty(index = 2)
    private String userName;
    @ApiModelProperty("创建时间")
    // @ExcelProperty(index = 3, converter = LocalDateTimeConvertor.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
