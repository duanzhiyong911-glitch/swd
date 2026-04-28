package com.swd.ljdw.user.entity.dto.res.department;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/2/1
 */
@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门简要信息树层级响应实体", parent = AbstractDeptBriefTree.class)
public class DeptBriefTreeResDto extends AbstractDeptBriefTree<DeptBriefTreeResDto> {
    @ApiModelProperty("父级部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("部门层级")
    private Integer deptLevel;
    @ApiModelProperty("父链路")
    private String parentLink;

    public static DeptBriefTreeResDto asTree(List<DeptBriefTreeResDto> nodeList, Long rootParentId) {
        return DeptBriefTreeResDto.asTree(nodeList,
                DeptBriefTreeResDto::getDeptLevel, DeptBriefTreeResDto::getDeptId, DeptBriefTreeResDto::getParentId, DeptBriefTreeResDto::getParentLinkIdList,
                rootParentId);
    }

    @ApiModelProperty(hidden = true)
    public List<Long> getParentLinkIdList() {
        return Arrays.stream(StringUtils.split(getParentLink(), '.'))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
}
