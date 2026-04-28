package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
public class AccTotalTimeRespDto {

    @ApiModelProperty("ACC总打火时长（min）")
    private Long sum;

}
