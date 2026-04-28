package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author 20438
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteVideoPeriodReqDto {
    @ApiModelProperty("设备id")
    private List<Long> carIds;
    @ApiModelProperty(value = "版本id")
    private Long versionId;
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
}
