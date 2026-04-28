package com.swd.ljdw.api.pojo.location.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * The type Over view mileage req dto.
 *
 * @author work_
 */
@Data
@Accessors(chain = true)
public class OverViewMileageReqDto {

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    /**
     * The Imeis.
     */
    @ApiModelProperty(value = "imei列表")
    private List<String> imeis;
}
