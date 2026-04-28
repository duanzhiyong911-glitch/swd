package com.swd.ljdw.api.pojo.user.punchtimerule;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePunchTimeRuleVo implements Serializable {
    private static final long serialVersionUID = 4566890326679074502L;

    @ApiModelProperty(value = "自增pk")
    private Long ruleId;
    @ApiModelProperty(value = "设备IMEI")
    private String imei;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "逻辑删除状态。0：正常，1：删除")
    private Boolean deleted;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    @ApiModelProperty(value = "备注")
    private String remark;

}
