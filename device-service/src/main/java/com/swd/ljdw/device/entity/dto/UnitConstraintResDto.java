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
@ApiModel(description = "带单位限定值返回实体")
public class UnitConstraintResDto {
    @ApiModelProperty("转换倍数")
    private String multiple;
    @ApiModelProperty("展示名称翻译编码")
    private String displayName;
    @ApiModelProperty("展示名称显示文本")
    private String displayNameStr;
    @ApiModelProperty("起始值")
    private String start;
    @ApiModelProperty("截止值")
    private String end;

    public static void transferAll(List<UnitConstraintResDto> unitConstraintList, Map<Integer, String> transMap) {
        if (CollectionUtils.isEmpty(unitConstraintList)) {
            return;
        }
        for (UnitConstraintResDto unitConstraint : unitConstraintList) {
            unitConstraint.transfer(transMap);
        }
    }

    private void transfer(Map<Integer, String> transMap) {
        setDisplayNameStr(Objects.isNull(getDisplayName()) ? null : transMap.get(Integer.valueOf(getDisplayName())));
    }
}
