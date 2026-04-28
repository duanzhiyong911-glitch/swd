package com.swd.ljdw.function.pack.entity.pojo.function;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "版本功能树结构")
public class VersionOverviewFunctionTreeVo {

    @ApiModelProperty("功能id")
    private Long funcId;

    @ApiModelProperty("父级功能id")
    private Long parentId;

    @ApiModelProperty("功能名称")
    private String funcName;
//
//    @ApiModelProperty("功能编码")
//    private String funcCode;
//
//    @ApiModelProperty("功能类型")
//    private Integer funcType;
//
//    @ApiModelProperty("业务类型：1.toB 2.toC")
//    private Integer buzType;

    @ApiModelProperty("排序号")
    private Integer sort;

    @ApiModelProperty("版本功能标记")
    private List<VersionOverviewFunctionMarkVo> markVoList = new ArrayList<>();

    @ApiModelProperty("功能子节点")
    private List<VersionOverviewFunctionTreeVo> children = new ArrayList<>();

}
