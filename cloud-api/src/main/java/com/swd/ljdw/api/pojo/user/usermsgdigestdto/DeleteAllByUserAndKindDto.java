package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 根据用户和消息类型删除用户摘要消息
 * @create 2023-08-17 17:40
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteAllByUserAndKindDto {

    @ApiModelProperty(value = "主类型")
    private Integer primaryKind;

    @ApiModelProperty(value = "用户id")
    private Long fkId;

    @ApiModelProperty(value = "用户类型")
    private Integer fkIdType;

    @ApiModelProperty(value = "已读标识")
    private Boolean readFlag;

    @ApiModelProperty(value = "副类型")
    private Integer minorKind;
}
