package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yanzu
 * @description 批量删除入参
 * @create 2023-09-01 15:34
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteAllDto {

    @ApiModelProperty(value = "主要类型")
    private List<Integer> primaryKinds;
    @ApiModelProperty(value = "用户id")
    private Long fkId;
    @ApiModelProperty(value = "用户类型")
    private Integer fkIdType;
    @ApiModelProperty(value = "是否已读")
    private Boolean readFlag;
    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;
}
