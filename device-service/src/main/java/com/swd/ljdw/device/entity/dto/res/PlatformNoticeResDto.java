package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.device.entity.dto.mid.FeedbackReplyDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/4/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("平台通知实体")
public class PlatformNoticeResDto {
    @ApiModelProperty("过期")
    private ExpireOverViewResDto expire;
    @ApiModelProperty("反馈")
    private FeedbackReplyDto reply;
    @ApiModelProperty("续费")
    private RenewReadOverViewResDto renew;
}
