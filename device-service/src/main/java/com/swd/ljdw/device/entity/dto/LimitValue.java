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
 * @since 2023/5/5
 */
@Data
@ApiModel(description = "指令参数限定值")
public class LimitValue {
    @ApiModelProperty(value = "对应取值", required = true)
    String value;
    @ApiModelProperty(value = "对应展示值", required = true)
    String displayName;

    public static void transferAll(List<LimitValue> limitValueList, Map<Integer, String> transMap) {
        if (CollectionUtils.isEmpty(limitValueList)) {
            return;
        }
        for (LimitValue limitValue : limitValueList) {
            limitValue.transfer(transMap);
        }
    }

    private void transfer(Map<Integer, String> transMap) {
        setDisplayName(Objects.isNull(getDisplayName()) ? null : transMap.get(Integer.valueOf(getDisplayName())));
    }
}
