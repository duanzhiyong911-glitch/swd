package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 11:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("公告更新入参")
public class ProclamatUpdateReqDto {

    @ApiModelProperty("公告ids")
    private String proclamatIds;

}
