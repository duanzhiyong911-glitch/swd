package com.swd.ljdw.commons.pojo.translate;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.List;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Getter
public enum DoorEventStatTableHeaders {

    /**
     * 开关门统计
     */
    DOOR_EVENT_STAT(1380),

    /**
     * 门磁
     */
    DOOR_CONTACT(1386),

    NO(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    MACHINE(527),

    /**
     * 门磁编号
     */
    DOOR_CONTACT_NUMBER(1387),

    /**
     * 名称
     */
    NAME(1381),

    /**
     * 开门开始时间
     */
    DOOR_OPEN_TIME(1382),

    /**
     * 开门结束时间
     */
    DOOR_CLOSE_NUMBER(1383),

    /**
     * 开门时长
     */
    DOOR_OPEN_DURATION(1384),

    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    ;

    private Integer transCode;

    DoorEventStatTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

    public static List<Integer> CONTENT_HEADER_TRANS_CODE_LIST = Lists.newArrayList(NO.getTransCode(), MACHINE.getTransCode(),
            DOOR_CONTACT_NUMBER.getTransCode(), NAME.getTransCode(), DOOR_OPEN_TIME.getTransCode(), DOOR_CLOSE_NUMBER.getTransCode(),
            DOOR_OPEN_DURATION.getTransCode(), ADDRESS.getTransCode());
}
