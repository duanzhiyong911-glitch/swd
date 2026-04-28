package com.swd.ljdw.multimedia.constant;

public class PackageConstant {
    /**
     * 文件上传FTP指令 格式：FTP*报警标识号
     */
    public static final String FTP_UPLOAD_REQUEST = "FTP*UPLOAD*REQUEST#";
    public static final String FTP_CANCEL_REQUEST = "FTP*CANCEL*REQUEST#";

    /**
     * 任务执行条件 用 bit 位表示：
     * bit0：WIFI，为 1 时表示 WI-FI 下可下载；
     * bit1：LAN，为 1 时表示 LAN 连接时可下载；
     * bit2：3G/ 4G，为 1 时表示 3G/ 4G 连接时可下载
     */
    // 仅wifi下可下载（已弃用）
    public static final String TASK_EXEC_CONDITION_WIFI = "4";
    // 仅LAN下可下载（已弃用）
    public static final String TASK_EXEC_CONDITION_LAN = "2";
    // 仅3G/4G下可下载（已弃用）
    public static final String TASK_EXEC_CONDITION_3G_4G = "1";
    // wifi/LAN/3G/4G下均可下载
    public static final String TASK_EXEC_CONDITION_ALL_DEFAULT = "7";
    public static final String TASK_EXEC_CONDITION_ALL_OTHER = "255";
    // wifi/LAN下均可下载（已弃用）
    public static final String TASK_EXEC_CONDITION_WIFI_LAN = "6";
}
