package com.swd.ljdw.device.entity.dto.mid;

import com.swd.ljdw.commons.service.FkInfoSource;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/31 9:36
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserMsgDigestDto implements FkInfoSource {

    private String digestId;
    private String title;
    private String createUTCTime;
    /**1 告警类型 2到期提醒 3:里程保养*/
    private Integer primaryKind;
    /**消息摘要  3-1 前100km ，3-2*/
    private Integer minorKind;
    private Boolean readFlag;
    private Long fkId;
    private Integer fkIdType;
    private String detailId;
    /**扩展数据*/
    private String exData;

    /**
     * 默认未读
     */
    public UserMsgDigestDto(String createUTCTime, Integer primaryKind, Long fkId, Integer fkIdType) {
        this.createUTCTime = createUTCTime;
        this.primaryKind = primaryKind;
        this.readFlag = Boolean.FALSE;
        this.fkId = fkId;
        this.fkIdType = fkIdType;
    }

    public UserMsgDigestDto(String digestId, String createUTCTime, CarMaintenance maintenance) {
        this.digestId = digestId;
        this.title = maintenance.getMachineName();
        this.createUTCTime = createUTCTime;
        this.readFlag = Boolean.FALSE;
        this.primaryKind = UserMsgDigestKindConstant.MAINTENANCE;
        this.detailId = digestId;
    }
}
