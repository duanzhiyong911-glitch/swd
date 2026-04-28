package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 13:44
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("主题删除入参")
public class TopicDelReqDto {

    @ApiModelProperty("主题ids")
    private Long[] topicids;

}
