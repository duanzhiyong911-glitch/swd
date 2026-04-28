package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/5/30
 */
@Data
@ApiModel(description = "带单位限定值")
public class UnitConstraint {
    @ApiModelProperty(value = "转换倍数", required = true)
    private String multiple;
    @ApiModelProperty(value = "展示名称", required = true)
    private String displayName;
    @ApiModelProperty(value = "取值范围", required = true)
    private Range valueRange;

    public static void transferAll(List<UnitConstraint> unitConstraintList, Map<Integer, String> transMap) {
        if (CollectionUtils.isEmpty(unitConstraintList)) {
            return;
        }
        for (UnitConstraint unitConstraint : unitConstraintList) {
            unitConstraint.transfer(transMap);
        }
    }

    private void transfer(Map<Integer, String> transMap) {
        setDisplayName(Objects.isNull(getDisplayName()) ? null : transMap.get(Integer.valueOf(getDisplayName())));
    }
}
