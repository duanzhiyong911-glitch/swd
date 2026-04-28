package com.swd.ljdw.function.pack.entity.pojo.function;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunctionVo {

    @ApiModelProperty("功能id")
    private Long funcId;

    @ApiModelProperty("功能名称")
    private String funcName;

    @ApiModelProperty("功能编码")
    private String funcCode;

    @ApiModelProperty("功能类型")
    private Integer funcType;

    @ApiModelProperty("业务类型：1.toB 2.toC")
    private Integer buzType;

    @ApiModelProperty("分组名")
    private String groupName;

    @ApiModelProperty("分类")
    private String catalog;

}
