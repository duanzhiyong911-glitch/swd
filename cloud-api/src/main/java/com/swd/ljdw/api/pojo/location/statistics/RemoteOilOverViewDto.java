package com.swd.ljdw.api.pojo.location.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @Description OilOverViewDto
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class RemoteOilOverViewDto implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "目标部门id")
    private Long entId;
    @ApiModelProperty(value = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    @ApiModelProperty(value = "是否过滤,默认过滤")
    private Boolean filter;
    @ApiModelProperty(value = "分组id")
    private Integer groupId;
    @ApiModelProperty(value = "页码")
    private Integer pageIndex;
    @ApiModelProperty(value = "每页数量")
    private Integer pageSize;
    private List<CarDto> treeCars;
    private TokenUser user;

    public RemoteOilOverViewDto(Long entId, String startTime, String endTime, Integer mapType, Boolean filter, Integer groupId, Integer pageIndex, Integer pageSize) {
        this.entId = entId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.mapType = mapType;
        this.filter = filter;
        this.groupId = groupId;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }
}
