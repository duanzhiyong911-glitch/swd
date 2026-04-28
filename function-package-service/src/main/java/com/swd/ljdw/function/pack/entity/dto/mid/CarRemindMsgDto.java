package com.swd.ljdw.function.pack.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarRemindMsgDto {
    /**到期提醒消息id*/
    private String remindMsgId;
    /**项目名称*/
    private String itemName;
    /**	提醒时间UTC*/
    private String remindTime;
    /**备注*/
    private String remark;
    /**车辆id*/
    private Long carId;
    /**设备名称*/
    private String machineName;
    /**用户id*/
    private Long userId;
    /**用户类型*/
    private Integer userType;
    /**创建时间*/
    private String createTime;
    /**是否已读：1已读，0未读*/
    private Boolean readFlag;

}
