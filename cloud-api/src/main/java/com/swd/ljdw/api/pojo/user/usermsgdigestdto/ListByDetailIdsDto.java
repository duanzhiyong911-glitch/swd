package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 根据消息详情id获取用户摘要消息列表
 * @create 2023-08-17 18:01
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListByDetailIdsDto {

    @ApiModelProperty(value = "消息详情id")
    private String detailIds;

    @ApiModelProperty(value = "用户id")
    private Long fkId;

    @ApiModelProperty(value = "用户类型")
    private Integer fkIdType;

}
