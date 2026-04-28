package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TTSControlReq {

    /**
     * 车辆id
     */
    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;

    /**
     * 终端读播内容
     */
    @ApiModelProperty(value = "终端读播内容", required = true)
    private String content;

}
