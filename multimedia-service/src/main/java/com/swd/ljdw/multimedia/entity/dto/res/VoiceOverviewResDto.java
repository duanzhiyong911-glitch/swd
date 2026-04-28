package com.swd.ljdw.multimedia.entity.dto.res;

import com.swd.ljdw.multimedia.entity.po.VoiceMessagePo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/6/17
 */
@Data
@ApiModel("录音概览响应实体")
public class VoiceOverviewResDto {
    @ApiModelProperty("录音消息")
    private VoiceMessagePo message;
    @ApiModelProperty("未读数量")
    private Integer unReadCount;
}
