package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PushRuleBatchDto {

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "电子邮件")
    private String email;

    @ApiModelProperty(value = "推送规则列表")
    private List<PushRuleDto> pushRules;

}
