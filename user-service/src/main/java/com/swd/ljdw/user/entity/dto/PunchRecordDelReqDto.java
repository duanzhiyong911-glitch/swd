package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/14 15:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("打卡记录删除入参")
public class PunchRecordDelReqDto {

    @ApiModelProperty("打卡记录ids")
    private Long[] recordIds;

}
