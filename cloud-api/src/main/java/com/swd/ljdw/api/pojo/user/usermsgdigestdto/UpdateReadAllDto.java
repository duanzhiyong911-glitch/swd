package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yanzu
 * @description 用户摘要消息全部已读入参
 * @create 2023-08-17 17:52
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReadAllDto {

    @ApiModelProperty(value = "主类型")
    private List<Integer> primaryKind;

    @ApiModelProperty(value = "用户id")
    private Long fkId;

    @ApiModelProperty(value = "用户类型")
    private Integer fkIdType;

    @ApiModelProperty(value = "副类型")
    private Integer minorKind;
}
