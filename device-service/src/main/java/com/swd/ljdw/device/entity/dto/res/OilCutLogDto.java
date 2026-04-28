package com.swd.ljdw.device.entity.dto.res;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OilCutLogDto {

    @ApiModelProperty("断油电状态（0解锁，1锁定,默认是0）")
    private Integer oilType;

    @ApiModelProperty("发送状态（0失败，1成功,默认是1）")
    private Integer sendStatus;

    @ApiModelProperty("发送时间")
    private String sendTime;

}
