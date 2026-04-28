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
@ApiModel(description = "指令参数限定值返回实体")
public class LimitValueResDto {
    @ApiModelProperty("对应取值")
    String value;
    @ApiModelProperty("对应展示值翻译编码")
    String displayName;
    @ApiModelProperty("对应展示值")
    String displayNameStr;

    public static void transferAll(List<LimitValueResDto> limitValueList, Map<Integer, String> transMap) {
        if (CollectionUtils.isEmpty(limitValueList)) {
            return;
        }
        for (LimitValueResDto limitValue : limitValueList) {
            limitValue.transfer(transMap);
        }
    }

    private void transfer(Map<Integer, String> transMap) {
        setDisplayNameStr(Objects.isNull(getDisplayName()) ? null : transMap.get(Integer.valueOf(getDisplayName())));
    }
}
