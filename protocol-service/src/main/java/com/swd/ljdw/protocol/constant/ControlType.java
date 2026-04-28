package com.swd.ljdw.protocol.constant;

public class ControlType {
    // 控制类型 (用于指令下发 0:查询指令 1:设置指令 2:控制指令 3:录音 4:自定义 5:远程抓拍)
    public static final Integer  REMOTE_TYPE_QUERY = 0;
    public static final Integer  REMOTE_TYPE_SET = 1;
    public static final Integer  REMOTE_TYPE_CONTROL = 2;
    public static final Integer REMOTE_TYPE_VOICE = 3;
    public static final Integer REMOTE_TYPE_CUSTOM = 4;
}
