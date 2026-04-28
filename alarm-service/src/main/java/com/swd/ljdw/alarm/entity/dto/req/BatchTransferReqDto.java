package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2025/6/3
 */
@Data
public class BatchTransferReqDto {
    @ApiModelProperty("复制的目标id")
    @NotNull(transCode = "10190")
    private Long targetObjectId;
    @ApiModelProperty("对象类型")
    @NotNull(transCode = "10190")
    private Integer objectType;
    @ApiModelProperty("需要复制的围栏Id列表，以英文逗号分隔")
    @NotNull(transCode = "10191")
    private String carfenceIds;
}
