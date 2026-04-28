package com.swd.ljdw.multimedia.constant;

public class TerControlConstant {
    public static int CONTROL_RET_OK = 1;// 下发成功
    public static int CONTROL_RET_OFFLINE = 2;// 不在线
    public static int CONTROL_RET_NOT_SUPPORT = 3;// 终端不支持
    public static int CONTROL_RET_ADD_OFFLINE_ORDER = 4;// 添加离线指令
    public static int CONTROL_RET_RSP_SUCC = 10; //终端回复操作成功
    public static int CONTROL_RET_RSP_FAIL = 11;//终端回复操作失败
    
    public static int TER_RESULT_OK = 0;//CONTROL_RET_RSP_SUCC = 10

    public static String CONTROL_RET_RSP_SUCC_CONTENT = "OK";
}
