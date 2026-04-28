package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * LBS信息
 * @author admin
 */
@Data
public class LBSInfo implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 移动用户所属国家代号 Mobile Country Code(MCC)
     */
    private Integer mcc;
    /**
     * 移动网号码 Mobile Network Code(MNC)
     */
    private Integer mnc;
    /**
     * 位置区码 Location Area Code (LAC)
     */
    private Integer lac;
    /**
     * 移动基站 Cell Tower ID(Cell ID)
     */
    private Integer cellId;

    /**
     * 信号
     */
    private Integer signal;

}
