package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum EmailTemplate {
    /** 查看链接 */
    SHOW_LINK(1),
    /** 链接有效期 */
    LINK_VALIDITY_PERIOD(2),
    /** 视频/照片 */
    VIDEO_PHOTO(164),
    /** 您好 */
    HELLO(156),
    /** 地点 */
    PLACE(157),
    /** 这是报警消息，请不要回复此消息。 */
    DO_NOT_REPLY(158),
    /** 您的设备有一条报警消息，请及时处理！ */
    NOTICE(160),
    /** 设备名称 */
    MACHINE_NAME(161),
    /** 报警类型 */
    ALARM_TYPE(162),
    /** 速度 */
    SPEED(163),
    /**限速*/
    SPEED_LIMIT(165),
    /** 报警时间 */
    ALARM_TIME(155),
    /** 载重 */
    HEAVY_DUTY(500),
    /**
     * 门磁
     */
    DOOR_CONTACT(1386)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (EmailTemplate value : EmailTemplate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EMAIL_PUSH;
    // TODO 翻译编码
    private final Integer transCode;

    EmailTemplate(Integer transCode) {
        this.transCode = transCode;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.stream(EmailTemplate.values())
                .map(EmailTemplate::getTransCode)
                .map(Objects::toString)
                .collect(Collectors.joining(",")));
    }

}
