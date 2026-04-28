package com.swd.ljdw.device.entity.pojo;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class TaskReq extends CommonBaseReq {

    @ApiModelProperty(value = "目标企业id")
    private Long targetEntId;

    @ApiModelProperty(value = "企业名称")
    private String entName;
    /**
     * 1 包含下级， 0 否
     */
    @ApiModelProperty(value = "1 包含下级， 0 否")
    private Boolean subflag;
    /**
     * 任务状态， 1： 待执行， 2： 执行中， 3： 执行失败， 4 执行成功
     */
    @ApiModelProperty(value = "任务状态， 1： 待执行， 2： 执行中， 3： 执行失败， 4 执行成功")
    private Integer state;
    /**
     * 0 : 未下载， 1 已下载
     */
    @ApiModelProperty(value = "0 : 未下载， 1 已下载")
    private Boolean download;

    /**
     * 1： 自定义车数据导出， 2： 打卡统计,  3：轨迹回放
     */
    @ApiModelProperty(value = "1： 自定义车数据导出， 2： 打卡统计,  3：轨迹回放")
    private Integer businessType;

    @ApiModelProperty(value = "多个企业id")
    private List<Long> entIds;
}
