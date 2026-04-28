package com.swd.ljdw.user.entity.dto.res.department;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.pojo.AbstractTree;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/2/21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门基础信息实体", parent = AbstractTree.class)
public class AbstractDeptBriefTree<T> extends AbstractTree<T> {
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;
}
