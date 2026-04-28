package com.swd.ljdw.location.entity.dto.comsumer;

import java.io.Serializable;

/**
 * LBS信息
 */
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


    public Integer getMcc() {
        return mcc;
    }

    public void setMcc(Integer mcc) {
        this.mcc = mcc;
    }

    public Integer getMnc() {
        return mnc;
    }

    public void setMnc(Integer mnc) {
        this.mnc = mnc;
    }

    public Integer getLac() {
        return lac;
    }

    public void setLac(Integer lac) {
        this.lac = lac;
    }

    public Integer getCellId() {
        return cellId;
    }

    public void setCellId(Integer cellId) {
        this.cellId = cellId;
    }

    public Integer getSignal() {
        return signal;
    }

    public void setSignal(Integer signal) {
        this.signal = signal;
    }

    @Override
    public String toString() {
        return "LBSInfo{" +
                "mcc=" + mcc +
                ", mnc=" + mnc +
                ", lac=" + lac +
                ", cellId=" + cellId +
                '}';
    }
}
