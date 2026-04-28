package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class MqMsgIdConstant {
    /**GEO变更*/
    public static final int MQ_MSG_ID_GEO_UPDATE = 1;
    /**设备告警开关变更*/
    public static final int MQ_MSG_ID_ALARM_SWITCH_UPDATE = 2;
    /**树组件服务启动*/
    public static final int MQ_MSG_ID_TREE_START = 3;
    /**删除风控电子围栏*/
    public static final int MQ_MSG_ID_CAR_FENCE_DEL = 4;
    /**修改风控电子围栏*/
    public static final int MQ_MSG_ID_CAR_FENCE_EDIT = 5;
    /**增加风控电子围栏绑定*/
    public static final int MQ_MSG_ID_CAR_FENCE_BOUND_ADD = 6;
    /**删除风控电子围栏绑定*/
    public static final int MQ_MSG_ID_CAR_FENCE_BOUND_DEL = 7;
    /**增加二押点*/
    public static final int MQ_MSG_ID_USER_FENCE_ADD = 8;
    /**修改二押点*/
    public static final int MQ_MSG_ID_USER_FENCE_EDIT = 9;
    /**删除二押点*/
    public static final int MQ_MSG_ID_USER_FENCE_DEL = 10;
    /**车辆划拨*/
    public static final int MQ_MSG_ID_CAR_TRAN = 11;
    /**车辆删除*/
    public static final int MQ_MSG_ID_CAR_DEL = 12;
    /**用户划拨*/
    public static final int MQ_MSG_ID_USER_TRAN = 13;
    /**用户删除*/
    public static final int MQ_MSG_ID_USER_DEL = 14;
    /**油量变更*/
    public static final int MQ_MSG_ID_OIL_CHANGE = 15;
    /**网关设备定位*/
    public static final Integer QUEUE_POSITION_ID = 100;

    public static final Integer QUEUE_MERGE_VOICE_ID = 200;
    /**网关设备批量定位*/
    public static final Integer QUEUE_BATCH_POSITION_MSG_ID = 101;
    /**录音消息id*/
    public static final Integer QUEUE_VOICE_ID = 200;
    /**录音分片消息id*/
    public static final Integer QUEUE_VOICE_CHUNK_ID = 201;
    /**录音分片上传完成消息id*/
    public static final Integer QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID = 202;
    /** 普通录音消息id */
    public static final Integer QUEUE_GENERAL_VOICE_ID = 203;
    /** 高清录音消息id */
    public static final Integer QUEUE_HD_VOICE_ID = 204;
    /**网关设备状态*/
    public static final Integer QUEUE_STATUS_ID = 300;

    public static final Integer QUEUE_MERGE_VOICE_EVENT_ID = 203;
    /**设备信息*/
    public static final Integer QUEUE_CAR_INFO_ID = 301;
    /**网关设备扫描枪*/
    public static final Integer QUEUE_SCANNER_ID = 400;
    /**网关设备照片*/
    public static final Integer QUEUE_PICTURE_ID = 500;
    /** 设备点火*/
    public static final int MSG_ID_ACC_ON = 1000;
    /** 设备熄火*/
    public static final int MSG_ID_ACC_OFF = 1001;
    /**远程控制*/
    public static final int MQ_MSG_ID_CONTROL_TER = 1001;
    /**远程控制回复*/
    public static final int MQ_MSG_ID_CONTROL_DOWN_RSP = -1001;
    /**设备延迟离线*/
    public static final int MQ_MSG_ID_DELAY_OFFLINE_TER = 1002;
    /** 设备发动期间的定位信息*/
    public static final int MSG_ID_POSITION = 1002;
    /**设备离线指令*/
    public static final int MQ_MSG_ID_OFFLINE_CMD_TER = 1004;
    /**导入车辆*/
    public static final int MQ_MSG_ID_CAR_IMPORT = 1111;
    /**车辆销售*/
    public static final int MQ_MSG_ID_CAR_SALE = 1112;
    /**车辆转移*/
    public static final int MQ_MSG_ID_CAR_TRANSFER = 1113;
    /** 车辆分配 */
    public static final int MQ_MSG_ID_CAR_ALLOCATE = 1114;
    /**续费通知*/
    public static final int MQ_MSG_ID_RECORD_NOTICE = 1115;
    /**批量续费通知*/
    public static final int MQ_MSG_ID_RECORD_NOTICE_BATCH = 1116;
    /** 批量插入*/
    public static final int ID_INSERT_BATCH_ARCHIVE_DATA = 1118;
    /** 里程归档 */
    public static final int ID_HANDLE_CAR_ARCHIVE_DATA = 1119;
    /** 里程归档（修复） */
    public static final int ID_FIX_CAR_ARCHIVE_DATA = 1120;
    /**自定义数据导出任务*/
    public static final int MQ_MSG_ID_CUSTOM = 1211;
    /**打卡统计导出任务*/
    public static final int MQ_MSG_ID_PUNCH_STA = 1212;
    /**历史轨迹导出任务*/
    public static final int MQ_MSG_ID_HISTORY_TRACE = 1213;
    /** 手动导出msgId */
    public static final Integer MQ_MSG_ID_EXPORT_TASK_MANUAL = 1310;
    /** 每天定时导出msgId */
    public static final Integer MQ_MSG_ID_EXPORT_TASK_TIMED_DAILY = 1311;
    /** 每周定时导出msgId */
    public static final Integer MQ_MSG_ID_EXPORT_TASK_TIMED_WEEKLY = 1312;
    /** 每月定时导出msgId */
    public static final Integer MQ_MSG_ID_EXPORT_TASK_TIMED_MONTHLY = 1313;
    /**推送位置*/
    public static final int MQ_MSG_ID_TER_POS = 2001;
    /**告警推送*/
    public static final int MQ_MSG_ID_TER_ALARM = 2002;
    /**到期提醒推送*/
    public static final int MQ_MSG_ID_REMIND = 2003;
    /**打卡推送*/
    public static final int QUEUE_PUNCH_ALARM_ID = 2003;
    /**邮件推送*/
    public static final int MQ_MSG_ID_ALARM_EMAIL = 2004;
    /**指令发送结果推送*/
    public static final int MQ_MSG_ID_ORDER = 2005;
    /**设备激活*/
    public static final int MQ_MSG_ID_TER_ACTIVE = 2006;
    /**设备在线*/
    public static final int MQ_MSG_ID_TER_ONLINE = 2007;
    /**设备离线*/
    public static final int MQ_MSG_ID_TER_OFFLINE = 2008;
    /**报表导出文件邮箱推送*/
    public static final int MQ_MSG_ID_EXPORT_TASK_EMAIL = 2009;
    /**设备里程保养邮箱推送*/
    public static final int MQ_MSG_ID_MAINTENANCE_EMAIL = 2015;
    /**邮箱验证*/
    public static final int MQ_MSG_ID_EMAIL_CAPTCHA = 2020;
    /**车辆过期动态更新 (续费/更改过期时间时触发)*/
    public static final int MQ_MSG_ID_CAR_EXPIRED_DYNAMIC_UPDATE = 2022;
    /**车辆转移/销售的 更新到期统计*/
    public static final int MQ_MSG_ID_CAR_EXPIRED_SALE_TRANSFER = 2023;
    /**网关批量附件*/
    public static final int MQ_MSG_ID_FILE_BATCH = 3001;
    /**网关附件*/
    public static final int MQ_MSG_ID_FILE_DATA = 3002;
    /**网关附件上传完成*/
    public static final int MQ_MSG_ID_FILE_UPLOAD_FINISHED = 3003;
    /**网关附件分片*/
    public static final int MQ_MSG_ID_FILE_CHUNK = 3004;
    /**网关附件分片上传完成*/
    public static final int MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED = 3005;
    /**C端APP-车辆导入msgId*/
    public static final Integer MQ_MSG_ID_TO_CLIENT_CAR_IMPORT = 4001;
    /**C端APP-车辆功能添加msgId*/
    public static final Integer MQ_MSG_ID_TO_CLIENT_CAR_FUNCTION = 4002;
    /**C端APP-车辆删除msgId*/
    public static final Integer MQ_MSG_ID_TO_CLIENT_CAR_DELETE = 4003;
    /**ELHALCON定制用户邮箱验证码*/
    public static final int MQ_MSG_ID_EMAIL_ELHALCON_CAPTCHA = 9000;
    /**手机定位*/
    public static final int QUEUE_PHONE_POSITION_ID = 9001;

}
