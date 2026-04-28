package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * 告警参数
 *
 * @author icxx
 * @version 1.0
 * @author: saiuna
 * @Date: 2020 /10/10  14:10
 * @since 2022 -11-15 15:49:12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString
@ApiModel(value="AlarmReqVO", description="预警请求VO")
public class AlarmReqDto extends TimeRangePageDto {
    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String userName;

    /**
     * 设备型号
     */
    @ApiModelProperty(value = "设备型号")
    private String machineName;

    /**
     * 是否已读 true： 未读， false： 已读
     */
    @ApiModelProperty(value = "是否已读 true： 未读， false： 已读")
    private Boolean isNew;
    /**
     * The Map type.
     */
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    /**
     * 报警类型
     */
    @ApiModelProperty(value = "报警类型")
    private Integer alarmType;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private Long fkId;

    /**
     * 用户类型
     */
    @ApiModelProperty(value = "用户类型")
    private Integer fkIdType;

    /**
     * 查询内容
     */
    @ApiModelProperty(value = "查询内容")
    private String searchValue;

    /**
     * The Alarm type array.
     */
    @ApiModelProperty(value = "预警类型")
    private List<Integer> alarmTypeArray;

    @ApiModelProperty(value = "C端绑定的carIds，多个逗号分开")
    private String boundCarIds;

    /**
     * 时间查询方式 默认告警时间
     * 1: 告警时间
     * 2: 创建时间
     */
    @ApiModelProperty(value = "时间查询方式 默认告警时间 1: 告警时间 2: 创建时间")
    private Integer rangeType;

    /**
     * 创建时间开始
     */
    @ApiModelProperty(value = "创建时间开始")
    private String createTimeStart;

    /**
     * 创建时间结束
     */
    @ApiModelProperty(value = "创建时间结束")
    private String createTimeEnd;

    @ApiModelProperty(value = "消息客户端类型，1：PC；2：APP；3：两者")
    private Integer clientType;
}
