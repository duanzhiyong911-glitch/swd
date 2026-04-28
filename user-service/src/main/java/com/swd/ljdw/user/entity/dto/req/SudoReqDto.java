package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/19
 */
@Data
@ApiModel("快速登录请求实体")
public class SudoReqDto {
    @ApiModelProperty("企业id, 与成员id二选一，实现登录指定企业超管账号")
    private Long entId;
    @ApiModelProperty("成员id, 与企业id二选一, 两者都传优先成员id")
    private Long employeeId;
    @ApiModelProperty("相对UTC时间毫秒数(默认东八区8x3600)")
    private Integer timeZoneSecond;
    @ApiModelProperty("国家语言代码(默认简体中文)zh_CN/zh_HK")
    private String lang;
}
