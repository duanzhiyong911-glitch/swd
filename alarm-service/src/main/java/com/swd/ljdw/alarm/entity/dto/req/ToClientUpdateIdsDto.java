package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUpdateIdsDto {

    @ApiModelProperty(value = "id道号隔开")
    private String ids;
}
