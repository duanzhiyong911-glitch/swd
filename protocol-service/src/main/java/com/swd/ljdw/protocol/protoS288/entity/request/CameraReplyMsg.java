package com.swd.ljdw.protocol.protoS288.entity.request;

/**
 * @author LSY
 * @since 2022/11/28
 */
public class CameraReplyMsg {
    public static final Integer CAPTURE_SENDING = 0x01;
    public static final Integer RECEIVE_SUCCESS = 0x02;
    public static final Integer READY_TO_UPLOAD = 0x03;
    public static final Integer CONTRAST_SET = 0x04;
    public static final Integer PICTURE_CLEAR = 0x05;
    public static final Integer PICTURE_MEMORY = 0x06;
    public static final Integer SEND_SUCCESS = 0x07;
    public static final Integer PICTURE_INFO = 0x08;
    public static final Integer RESET = 0x09;
    public static final Integer CAPTURE_SUCCESS = 0x10;
    public static final Integer UPLOAD_TIME = 0x11;

    private Integer msgType;

    private String imei;

    private String controlRspData;

    public CameraReplyMsg(Integer msgType, String imei, String controlRspData) {
        this.msgType = msgType;
        this.imei = imei;
        this.controlRspData = controlRspData;
    }

    public Integer getMsgType() {
        return msgType;
    }

    public void setMsgType(Integer msgType) {
        this.msgType = msgType;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getControlRspData() {
        return controlRspData;
    }

    public void setControlRspData(String controlRspData) {
        this.controlRspData = controlRspData;
    }

    public static class CaptureSending extends CameraReplyMsg{
        private Integer chunkNum;

        private static final String CONTROL_RSP_DATA = "拍照正常，正在保存数据";

        public CaptureSending(String imei, Integer chunkNum) {
            super(CAPTURE_SENDING, imei, CONTROL_RSP_DATA);
            this.chunkNum = chunkNum;
        }

        public Integer getChunkNum() {
            return chunkNum;
        }

        public void setChunkNum(Integer chunkNum) {
            this.chunkNum = chunkNum;
        }
    }

    public static class ReceiveSuccess extends CameraReplyMsg {
        private static final String CONTROL_RSP_DATA = "单片机接收图片数据正常完成";
        public ReceiveSuccess(String imei) {
            super(RECEIVE_SUCCESS, imei, CONTROL_RSP_DATA);
        }
    }
}
