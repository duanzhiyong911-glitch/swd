package com.swd.ljdw.location.feign.dto;

import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@Data
@ToString
public class TaskDto implements Serializable {

    private static final long serialVersionUID = -7967189967104100328L;

    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    @ApiModelProperty(value = "导出类型，1：全选，2：自定义")
    private Integer exportType;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "目标用户ID")
    private Long targetUserId;

    @ApiModelProperty(value = "用户名称")
    private String userName;

    @ApiModelProperty(value = "是否包含下级，1：包含，0：不包含")
    private Boolean subflag;

    @ApiModelProperty(value = "任务状态，1：待执行，2：执行中，3：执行失败，4：执行成功")
    private Integer state;

    @ApiModelProperty(value = "是否已下载，0：未下载，1：已下载")
    private Boolean download;

    @ApiModelProperty(value = "导出字段，以逗号隔开")
    private String exportField;

    @ApiModelProperty(value = "进度，0-100")
    private Integer percents;

    @ApiModelProperty(value = "文件地址")
    private String url;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "执行开始时间")
    private String beginTime;

    @ApiModelProperty(value = "基础参数")
    private String baseParams;

    @ApiModelProperty(value = "状态参数")
    private String stateParams;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "用户Token")
    private TokenUser userDtoToken;

    /**
     * 1： 自定义车数据导出， 2： 打卡统计, 3: 驾驶行为统计
     */
    private Integer businessType;
    /**是否包含激活*/
    private Boolean active;

    @ApiModelProperty(value = "企业ID")
    private Long entId;

    @ApiModelProperty(value = "目标企业ID")
    private Long targetEntId;

    @ApiModelProperty(value = "企业名称")
    private String entName;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "任务类型: 0,基础字段和状态信息导出; 1,实时字段导出; 2,统计字段导出")
    private Integer exportDataType;

    @ApiModelProperty(value = "国际化",hidden = true)
    private String lang;

    private Integer timeZoneSecond;

    private String mileagePerfence;

    private String timeScale;

    public TaskDto() {
        this.percents = 0;
    }

    public Integer getPercents() {
        return percents > 100 ? 100 : percents;
    }

    public void setPercents(Integer percents) {
        //不能比之前小
        if (percents < this.percents) {
            return;
        }
        this.percents = percents;
    }

}
