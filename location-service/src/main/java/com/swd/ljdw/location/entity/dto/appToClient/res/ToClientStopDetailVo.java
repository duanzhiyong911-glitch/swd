package com.swd.ljdw.location.entity.dto.appToClient.res;

import com.swd.ljdw.api.pojo.location.business.StopDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description 停留统计详单返参
 * @Author ZCone
 * @Since 2022/11/19 14:39
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientStopDetailVo {

    @ApiModelProperty(value = "停留详情")
    private List<StopDetail> stopDetails;

    @ApiModelProperty(value = "总数")
    private Integer total = 0;
}
