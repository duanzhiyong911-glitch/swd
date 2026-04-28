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
public class UserMsgDigestDto {
    private Long digestId;
    private String title;
    private String createUTCTime;
    /**1 告警类型 2到期提醒 3:里程保养*/
    private Integer primaryKind;
    /**消息摘要  3-1 前100km ，3-2*/
    private Integer minorKind;
    private Boolean readFlag;
    private Long userId;
    private Integer userType;
    private String detailId;
    /**扩展数据*/
    private String exData;

    /**
     * 默认未读
     */
    public UserMsgDigestDto(String createUTCTime, Integer primaryKind, Long userId, Integer userType) {
        this.createUTCTime = createUTCTime;
        this.primaryKind = primaryKind;
        this.readFlag = Boolean.FALSE;
        this.userId = userId;
        this.userType = userType;
    }


}
