package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description
 * @create 2023-09-01 14:56
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAllReadByUserAndKindDto {
    @ApiModelProperty(value = "主类型")
    private Integer primaryKind;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "副类型")
    private Integer minorKind;
}
