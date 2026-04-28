package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 16:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("打卡时间规则删除入参")
public class PunchTimeRuleDelReqDto {

    @ApiModelProperty("打卡时间规则ids")
    private Long[] ruleIds;

}
