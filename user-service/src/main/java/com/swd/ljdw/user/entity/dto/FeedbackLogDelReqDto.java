package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 11:25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("反馈日志删除入参")
public class FeedbackLogDelReqDto {

    @ApiModelProperty("反馈日志ids")
    private Integer[] ids;

}
