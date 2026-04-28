package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yanzu
 * @description 用户摘要消息批量删除入参
 * @create 2023-08-17 17:28
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteByDetailIdsDto {

    @ApiModelProperty(value = "消息id集合")
    private List<String> maintainMsgIds;

    private Long fkId;

    private Integer fkIdType;
}
