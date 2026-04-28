package com.swd.ljdw.user.entity.dto.res.department;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/2/1
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门管理树响应实体", parent = AbstractDeptBriefTree.class)
public class GetDeptManagementResDto extends AbstractDeptBriefTree<GetDeptManagementResDto>{
    @ApiModelProperty("父级部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("部门层级")
    private Integer deptLevel;
    @ApiModelProperty("父链路")
    private String parentLink;

    @ApiModelProperty("直属成员数量")
    private Integer directlyEmployeeCnt = 0;
    @ApiModelProperty("部门内设备数量")
    private Integer directlyCarCnt = 0;

    @ApiModelProperty("成员数量（包含下级）")
    private Integer employeeCnt;
    @ApiModelProperty("设备数量（包含下级）")
    private Integer carCnt;

    public static GetDeptManagementResDto asTree(List<GetDeptManagementResDto> nodeList, Long rootParentId) {
        return GetDeptManagementResDto.asTree(nodeList,
                GetDeptManagementResDto::getDeptLevel, GetDeptManagementResDto::getDeptId, GetDeptManagementResDto::getParentId, GetDeptManagementResDto::getParentLinkIdList,
                rootParentId);
    }

    public void statics() {
        this.employeeCnt = this.directlyEmployeeCnt;
        this.carCnt = this.directlyCarCnt;
        List<GetDeptManagementResDto> subList = getSubList();
        if (CollectionUtils.isEmpty(subList)) {
            return;
        }
        subList.forEach(sub -> {
            sub.statics();
            this.employeeCnt += sub.getEmployeeCnt();
            this.carCnt += sub.getCarCnt();
        });
    }

    @ApiModelProperty(hidden = true)
    public List<Long> getParentLinkIdList() {
        return Arrays.stream(StringUtils.split(getParentLink(), '.'))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
}
