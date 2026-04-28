package com.swd.ljdw.multimedia.entity.pojo;

import java.io.Serializable;

/**
 * tVoiceMessage 录音指令记录
 * @author: saiuna
 * @Date: 2020/11/18  17:08
 */
public class VoiceMessage implements Serializable {

    private Long id;

    private Long userId;

    private Long carId;

    private Integer userType;

    /**
     * 设备名称
     */
    private String machineName;

    /**
     * 消息内容
     */
    private String msg;

    /**
     * 消息类型 1: 指令内容, 2: 执行回复, 3: 执行结果, 4: 录音文件, 5：5分钟约束检测
     */
    private Integer msgType;

    /**
     * 发送人  1:系统 2: 用户
     */
    private Integer sender;

    /**
     * 指令流水号
     */
    private String serNO;

    /**
     * 录音文件编号
     */
    private String voiceId;




    /**
     * 0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
     */
    private Integer state;

    /**
     * 是否已读 0 未读 1 已读
     */
    private Integer readFlag;

    private String createTime;

    private String updateTime;

    private String imei;

    /**
     * 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
     * @author: saiuna
     * @Date: 2020/11/26  13:58
     */
    private Integer voiceType;
    /**
     * 唯一id
     */
    private String requestId;
    /**
     * 非数据库字段 翻译展示
     * @author: saiuna
     * @Date: 2020/11/18  17:09
     */
    private String translation;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }


    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Integer getMsgType() {
        return msgType;
    }

    public void setMsgType(Integer msgType) {
        this.msgType = msgType;
    }

    public Integer getSender() {
        return sender;
    }

    public void setSender(Integer sender) {
        this.sender = sender;
    }

    public String getSerNO() {
        return serNO;
    }

    public void setSerNO(String serNO) {
        this.serNO = serNO;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }


    public Integer getReadFlag() {
        return readFlag;
    }

    public void setReadFlag(Integer readFlag) {
        this.readFlag = readFlag;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public String getVoiceId() {
        return voiceId;
    }

    public void setVoiceId(String voiceId) {
        this.voiceId = voiceId;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Integer getVoiceType() {
        return voiceType;
    }

    public void setVoiceType(Integer voiceType) {
        this.voiceType = voiceType;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("VoiceMessage{");
        sb.append("id=").append(id);
        sb.append(", userId=").append(userId);
        sb.append(", carId=").append(carId);
        sb.append(", userType=").append(userType);
        sb.append(", machineName='").append(machineName).append('\'');
        sb.append(", msg='").append(msg).append('\'');
        sb.append(", msgType=").append(msgType);
        sb.append(", sender=").append(sender);
        sb.append(", serNO='").append(serNO).append('\'');
        sb.append(", voiceId='").append(voiceId).append('\'');
        sb.append(", state=").append(state);
        sb.append(", readFlag=").append(readFlag);
        sb.append(", createTime='").append(createTime).append('\'');
        sb.append(", updateTime='").append(updateTime).append('\'');
        sb.append(", imei='").append(imei).append('\'');
        sb.append(", translation='").append(translation).append('\'');
        sb.append('}');
        return sb.toString();
    }
}