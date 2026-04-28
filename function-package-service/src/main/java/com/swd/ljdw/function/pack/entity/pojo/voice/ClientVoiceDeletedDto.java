package com.swd.ljdw.function.pack.entity.pojo.voice;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 回收站录音删除dto
 * @Author ZCone
 * @Since 2023/6/14 16:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceDeletedDto extends TimeRangePageDto {

    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "IMEI号")
    private String imei;

}
