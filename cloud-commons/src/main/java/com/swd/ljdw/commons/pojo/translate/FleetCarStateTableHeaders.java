package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

public enum FleetCarStateTableHeaders {
    /**
     * 统计类型（0:ACC开启统计、1:ACC关闭统计、2:超速统计、3:怠速统计、4:AC开统计、5:离线统计）
     */
    ACC_STRIKE_A_LIGHT(306,0, "ACC打火", "ACC fire"),
    ACC_BLANKING(307,1, "ACC熄火", "ACC off"),
    SPEED(239,2, "超速", "Super speed"),
    IDLING(231,3, "怠速", "Idle"),
    AC_ON(308,4, "AC开", "Air conditioning"),
    OFF_LINE(64,5, "离线", "Offline"),
    ;

    private Integer transCode;

    /**
     * 状态类型
     */
    private Integer statusType;
    /**
     * 状态类型中文描述
     */
    private String cn;
    /**
     * 状态类型英文描述
     */
    private String en;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (FleetCarStateTableHeaders value : FleetCarStateTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    FleetCarStateTableHeaders(Integer transCode, Integer statusType, String cn, String en) {
        this.transCode = transCode;
        this.statusType = statusType;
        this.cn = cn;
        this.en = en;
    }

    public Integer getStatusType() {
        return statusType;
    }

    public void setStatusType(Integer statusType) {
        this.statusType = statusType;
    }

    public String getCn() {
        return cn;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public Integer getTransCode() {
        return transCode;
    }

    public void setTransCode(Integer transCode) {
        this.transCode = transCode;
    }

    public static String getEnByStatusType(Integer type) {
        String res = "";
        for (FleetCarStateTableHeaders carStatus : FleetCarStateTableHeaders.values()) {
            if (carStatus.getStatusType().equals(type)) {
                res = carStatus.getEn();
            }
        }
        return res;
    }

    public static List<String> getEnLists() {
        return Arrays.stream(FleetCarStateTableHeaders.values())
                .map(FleetCarStateTableHeaders::getEn)
                .collect(Collectors.toList());
    }

}
