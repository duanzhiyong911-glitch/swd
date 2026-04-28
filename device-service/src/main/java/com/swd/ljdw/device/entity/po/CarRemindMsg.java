package com.swd.ljdw.device.entity.po;

import com.swd.ljdw.commons.service.FkInfoSource;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆提醒
 *
 * @author admin
 */
@Data
@ApiModel("到期提醒消息")
public class CarRemindMsg implements FkInfoSource {
    /**
     * 到期提醒消息id
     */
    @ApiModelProperty("到期提醒消息id")
    private String remindMsgId;
    /**
     * 项目名称
     */
    @ApiModelProperty("项目名称")
    private String itemName;
    /**
     * 提醒时间UTC
     */
    @ApiModelProperty("提醒时间UTC")
    private String remindTime;
    @ApiModelProperty("提醒时间")
    private String remindTimeLocal;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;
    /**
     * 车辆id
     */
    @ApiModelProperty("设备id")
    private Long carId;
    /**
     * 设备名称
     */
    @ApiModelProperty("设备名称")
    private String machineName;
    /**
     * 归属id
     */
    @ApiModelProperty("归属id")
    private Long fkId;
    /**
     * 归属ID类型 1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id
     */
    @ApiModelProperty("归属ID类型 1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id")
    private Integer fkIdType;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createTime;
    /**
     * 是否已读：1已读，0未读
     */
    @ApiModelProperty("是否已读：1已读，0未读")
    private Boolean readFlag;
}
