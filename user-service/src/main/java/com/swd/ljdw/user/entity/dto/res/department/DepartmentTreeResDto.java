package com.swd.ljdw.user.entity.dto.res.department;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.pojo.AbstractTree;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/3/6
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门树接口(包含对应设备数量)响应实体" , parent = AbstractTree.class)
public class DepartmentTreeResDto extends AbstractTree<DepartmentTreeResDto> {
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("层级")
    private Integer deptLevel;
    @ApiModelProperty("父链路")
    private String parentLink;
    @ApiModelProperty("直属设备数量")
    private Integer deviceCount;
    @ApiModelProperty("所有设备数量（包含下级）")
    private Integer allDeviceCount;

    public static DepartmentTreeResDto asTree(List<DepartmentTreeResDto> nodeList, Long rootParentId) {
        return EnterpriseTreeResDto.asTree(nodeList,
                DepartmentTreeResDto::getDeptLevel, DepartmentTreeResDto::getDeptId, DepartmentTreeResDto::getParentId, DepartmentTreeResDto::getParentLinkIdList,
                rootParentId);
    }

    public int setAndSumDeviceCount(Map<Long, Integer> departmentDeviceCount) {
        Integer count = departmentDeviceCount.get(getDeptId());
        int deviceCount = Objects.isNull(count) ? 0 : count;
        setDeviceCount(deviceCount);
        if (CollectionUtils.isNotEmpty(getSubList())) {
            for (DepartmentTreeResDto departmentTreeResDto : getSubList()) {
                deviceCount += departmentTreeResDto.setAndSumDeviceCount(departmentDeviceCount);
            }
        }
        setAllDeviceCount(deviceCount);
        return deviceCount;
    }

    @ApiModelProperty(hidden = true)
    public List<Long> getParentLinkIdList() {
        return Arrays.stream(StringUtils.split(getParentLink(), '.'))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }
}
