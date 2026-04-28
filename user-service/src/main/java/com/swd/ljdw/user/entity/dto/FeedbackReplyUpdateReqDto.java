package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 11:31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("反馈回复更新入参")
public class FeedbackReplyUpdateReqDto {

    @ApiModelProperty("反馈回复ids")
    private Integer[] replyIds;

}
