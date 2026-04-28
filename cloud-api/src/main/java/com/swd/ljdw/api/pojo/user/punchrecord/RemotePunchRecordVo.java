package com.swd.ljdw.api.pojo.user.punchrecord;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePunchRecordVo implements Serializable {
    private static final long serialVersionUID = -5567520329942578690L;

    @ApiModelProperty(value = "自增pk")
    private Long recordId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "打卡类型, 1: 上班; 2: 下班")
    private Integer type;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "校准经度")
    private Double lonc;

    @ApiModelProperty(value = "校准纬度")
    private Double latc;

    @ApiModelProperty(value = "设备名称-业务")
    private String machineName;

    @ApiModelProperty(value = "状态, 0: 正常; 1: 早退; 2: 迟到; 默认 0")
    private Integer state;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "打卡时间")
    private String punchTime;

    @ApiModelProperty(value = "业务-地址")
    private String address;

    @ApiModelProperty(value = "业务-所属用户")
    private String name;

}
