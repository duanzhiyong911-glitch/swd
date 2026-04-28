package com.swd.ljdw.protocol.protoIridium.entity;

/**
 * MO 头部数据结构
 * @author ch
 */
public class MoHeader {
    /**
     * 协议id
     */
    public int protocolId;
    /**
     * MO 数据总长度
     */
    public int moDataTotalLength;
    /**
     * MO 头部IEI
     */
    public int moHeaderIEI;
    /**
     * MO 元素长度
     */
    public int moElementLength;
    /**
     * 呼叫数据记录
     */
    public long cdrReference;
    /**
     * IMEI 卫星模组id
     */
    public String imei;
    /**
     * Session Status
     */
    public int sessionStatus;
    /**
     * MOMSN
     */
    public int momsn;
    /**
     * MOTMSN
     */
    public int mtmsn;
    /**
     * 时间OfSession
     */
    public long timeOfSession;
}