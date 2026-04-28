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
public class UserMsgPushRuleDto {
    private Long ruleId;
    private Long userId;
    private String mobileNumber;
    /** 分号隔开 */
    private String emailAddress;
    private Boolean generatePush;
    /** 逗号竖线隔开如 8,12|14,17 */
    private String pushUTCTimePeriod;
    /** 语言 */
    private String lang;
    /** 是否在网页端显示 */
    private Boolean clientPushFlag;

    public UserMsgPushRuleDto(Long userId, String mobileNumber, String emailAddress, Boolean generatePush, String pushUTCTimePeriod, String lang, Boolean clientPushFlag) {
        this.userId = userId;
        this.mobileNumber = mobileNumber;
        this.emailAddress = emailAddress;
        this.generatePush = generatePush;
        this.pushUTCTimePeriod = pushUTCTimePeriod;
        this.lang = lang;
        this.clientPushFlag = clientPushFlag;
    }
}
