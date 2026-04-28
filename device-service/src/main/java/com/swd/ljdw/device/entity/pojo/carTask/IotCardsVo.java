package com.swd.ljdw.device.entity.pojo.carTask;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.swd.ljdw.device.util.CarBusinessUtil;

public class IotCardsVo {
    /**
     * 卡号
     */
    private String cardNo;
    private String iccid;
    /**
     * 卡状态
     * <pre>
     *  0: 正常
     *  1: 空号
     *  2: 到期停机
     *  3: 超额停机停网络GPRS
     *  4: 未开套餐
     *  5: 待开机
     *  6: 待开gprs </pre>
     */
    private Integer abnormal;
    /**
     * 卡类型
     */
    private Integer cardType;

    /**
     * 流量状态 0：停： 1 开
     */
    private Integer ApnStatus;

    /**
     * 到期类型-针对到期时间的类型
     * <pre>
     * -1: 未知
     * 1:  正常，
     * 2： 即将到期，
     * 3： 异常： 卡状态为“空号、到期停机、超额停机、未开套餐、待复机
     * <pre/>
     */
    private Integer expireType;

    /**
     * 设备状态 1.开机 0.停机
     */
    private Integer deviceStatus;

    /**
     * 到期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String ExpireTime;
    /**
     * 流量到期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String FlowExpire;

    @JSONField(serialize=false)
    private String abnormalName;


    public IotCardsVo() {
    }

    public IotCardsVo(String iccid, Integer abnormal, Integer expireType) {
        this.iccid = iccid;
        this.abnormal = abnormal;
        this.expireType = expireType;
        ExpireTime = "";
        FlowExpire = "";
    }

    public Integer getExpireType() {
        return expireType;
    }

    public void setExpireType(Integer expireType) {
        this.expireType = expireType;
    }

    public String getIccid() {
        return iccid;
    }

    public void setIccid(String iccid) {
        this.iccid = iccid;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public Integer getAbnormal() {
        return abnormal;
    }

    public void setAbnormal(Integer abnormal) {
        this.abnormal = abnormal;
    }

    public Integer getCardType() {
        return cardType;
    }

    public void setCardType(Integer cardType) {
        this.cardType = cardType;
    }

    public String getExpireTime() {
        return ExpireTime;
    }

    public void setExpireTime(String expireTime) {
        ExpireTime = expireTime;
    }

    public String getFlowExpire() {
        return FlowExpire;
    }

    public void setFlowExpire(String flowExpire) {
        FlowExpire = flowExpire;
    }

    public String getAbnormalName() {
        return CarBusinessUtil.getIccidStateName(abnormal);
    }

    public Integer getApnStatus() {
        return ApnStatus;
    }

    public void setApnStatus(Integer apnStatus) {
        ApnStatus = apnStatus;
    }

    public Integer getDeviceStatus() {
        return deviceStatus;
    }

    public void setDeviceStatus(Integer deviceStatus) {
        this.deviceStatus = deviceStatus;
    }

    //    public void setAbnormalName(String abnormalName) {
//        this.abnormalName = abnormalName;
//    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("QueryCardsVo{");
        sb.append("cardNo='").append(cardNo).append('\'');
        sb.append("expireType='").append(expireType).append('\'');
        sb.append(", iccid='").append(iccid).append('\'');
        sb.append(", abnormal=").append(abnormal);
        sb.append(", ApnStatus=").append(ApnStatus);
        sb.append(", cardType=").append(cardType);
        sb.append(", ExpireTime='").append(ExpireTime).append('\'');
        sb.append(", FlowExpire='").append(FlowExpire).append('\'');
        sb.append(", abnormalName='").append(abnormalName).append('\'');
        sb.append(", deviceStatus='").append(deviceStatus).append('\'');
        sb.append('}');
        return sb.toString();
    }
}