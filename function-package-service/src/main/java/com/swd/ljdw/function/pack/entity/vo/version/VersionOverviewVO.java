package com.swd.ljdw.function.pack.entity.vo.version;

import com.swd.ljdw.function.pack.util.FunctionTreeBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本概览返参")
public class VersionOverviewVO {

    @ApiModelProperty("版本列表")
    private List<VersionListVo> versionList;
    @ApiModelProperty(value = "功能树列表")
    private List<FunctionTreeBuilder.TreeNode> functionTreeList;

}
