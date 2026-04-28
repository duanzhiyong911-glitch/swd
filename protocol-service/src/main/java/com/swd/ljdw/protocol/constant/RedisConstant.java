package com.swd.ljdw.protocol.constant;
/**
 * Redis产量
 * @author Leon
 * 2017年5月18日 下午5:09:43
 */
public class RedisConstant {
	/****************************设备相关*****************************/
    /**最后位置key*/
    public static final String REDIS_TER_LAST_POS = "pos";
    /**最后静止key*/
    public static final String REDIS_TER_LAST_STOP = "stop";
    /**最后报文时间*/
    public static final String REDIS_TER_LAST_PKGDT = "pkg";
    /** 摄像头id */
    public static final String CAMERA_ID = "cameraId";
    /**终端id*/
    public static final String REDIS_TER_ID = "id";
    /**终端类型*/
    public static final String REDIS_TER_TYPE = "type";
    /**空间对象*/
    public static final String REDIS_TER_GEO = "geo";
    /**油量*/
    public static final String REDIS_TER_OIL = "oil";
    /**风控电子围栏-存储车辆数据中*/
    public static final String REDIS_TER_CAR_FENCE = "riskgeo";
    /**车辆告警开关*/
    public static final String REDIS_TER_ALARM = "alarm";
    /**设备所在网关队列名称*/
    public static final String REDIS_TER_GATE_QUEUE = "gate";
    /**根据设备id查询imei*/
    public static final String REDIS_TER_MACHINEID_IMEI = "ter.imei";
    /**缓存列表key*/
    public static final String REDIS_TER_MACHINEID_OFFLINE = "ter.offline";
    /** 指令缓存 */
    public static final String REMOTE_CONTROL_MQ_MSG = "cmdMqMsg";
    /**风控电子围栏*/
    public static final String REDIS_TER_CARFENCE = "riskgeo.";
    /**车队围栏*/
    public static final String REDIS_FENCE_TEAM = "team.";
    /**二押点*/
    public static final String REDIS_TER_USERFENCE = "pawngeo.";
    /**在线状态*/
    public static final String REDIS_TER_ONLINE = "online";

    public static final String REDIS_TER_VIN = "vin";
    
    public static final String REDIS_TER_PROTO_NAME = "protoName";
    
    public static final String TER_ONLINE_YES = "1";
    
    public static final String TER_ONLINE_NO = "0";
	/**设备信息前缀*/
    public static final String TERMINAL_IMEI_HEAD = "ter.";

    public static final String TERMINAL_IMEI_HEAD_LATITUDE = "latitude.";
    
    public static final String CHANNEL_TCP = "channel.tcp";

    public static final String GATEWAY_VOICE = "voice.";
    public static final String GATEWAY_PICTURE = "picture.";
    public static final String GATEWAY_VIDEO_LIST = "video.list.";

    public static final String G612_Voltage = "G612:";

    /**
     * RTVS录像列表key
     */
    public static final String RTVS_VIDEO_LIST = "OCX_ORDERINFO_";

    public static final int GATEWAY_VOICE_TIMEOUT = 300;
    public static final int GATEWAY_PICTURE_TIMEOUT = 300;

//    /** 离线设备key前缀 */
//    public static final String OFFLINE_HEAD = "gateway.offline.";
    
    public static final String OFFLINE_SET = "gw.offline";
    
    public static final String UDP_SET = "gw.udp";
    
//    public static final String Order = "order";//旧网关

    public static final String Order = "gw.order.";
    public static final String Order_Video = "gw.order.video.";
    public static final String OrderControl = "gw.order.control.";
    public static final String ORDER_DELAY_SER_NO = "gw.order.delay.serNo.";

    public static final String SerNo = "ser.";

    public static final String SER_NO = "serNO:";
    /**120s超时*/
    public static final int DownFlowIdSec = 120;//3*24*60*60*1000;
    public static final int DownFlowIdSec30 = 30;//3*24*60*60*1000;

    public static final String REDIS_TER_WORK_MODE = "workMode";
    /**
     * S11远程关机工作模式
     */
    public static final String REDIS_TER_WORK_MODE_REMOTE_OFF = "4";

    /**
     * R56L-F 保存设备上传的录音Byte
     */
    public static final String REDIS_BIG_VOICE_LIST = "bigVoiceByteLists:";
    /**
     * R56L-F 保存设备上传的录音的最新时间记录
     */
    public static final String REDIS_BIG_VOICE_TIME = "bigVoiceUploadTime";
    /**
     * 远程关机假离线状态
     * 1：是
     * 0：否
     */
    public static final String REDIS_TER_REMOTE_OFFLINE_PREFIX = "remote.offline";
    public static final String REDIS_TER_REMOTE_OFFLINE_STATUS_YES = "1";
    public static final String REDIS_TER_REMOTE_OFFLINE_STATUS_NO = "0";
    public static final String REDIS_TER_TIMEZONE= "timezone";

    // 7天
    public static final Integer ATTACH_FILE_UPLOAD_FLAG_INVALID_CACHE_SECONDS = 60 * 60 * 24 * 7;
    /**
     * 附件hash键前缀，用于判断是否需要补传，例如 attachFile:唯一标识
     * field 区间开始偏移量
     * value 区间结束偏移量
     */
    public static final String ATTACH_FILE_HASH_KEY_PREFIX = "attachFile:";
    /** 文件数据键前缀，例如 attachFileData:唯一标识:偏移量:长度 */
    public static final String ATTACH_FILE_DATA_KEY_PREFIX = "attachFileData";
    /**
     * 附件set键前缀，用于判断是否需要补传，例如 attachFile:唯一标识
     * value 已接收的包序号
     */
    public static final String ATTACH_FILE_SET_KEY_PREFIX = "attachFile:";
    /** 文件数据键前缀， 例如 attachFileChunk:唯一标识:序号 */
    public static final String ATTACH_FILE_CHUNK_KEY_PREFIX = "attachFileChunk";
    /** 文件所属设备键前缀，例如 fileName:文件名 值为该文件所属imei */
    public static final String FILE_NAME_AND_IMEI_KEY_PREFIX = "fileName:";

    public static final String REDIS_KEY_DELIMITER = ":";

    public static final String VOICE_RECORDING_KEY = "voice_recording_";
    public static final String VOICE_RECORDING = "1";

    // R12L-C 登录标识key
    public static final String LOGIN_SIGN_KEY = "login_sign";

    // R12L-C 登录标识
    public static final String LOGIN_SIGN = "1";

    /** 自定义开关信号线类型 */
    public static final String CONSUME_SWITCH_SIGNAL = "consumeSwitchSignal";
    public static final String CONSUME_SWITCH_SIGNAL_DOOR = "DOOR";
    public static final String CONSUME_SWITCH_SIGNAL_AC = "AC";
    public static final String CONSUME_SWITCH_SIGNAL_LINE1 = "LINE1";
    public static final String CONSUME_SWITCH_SIGNAL_LINE2 = "LINE2";
    public static final String CONSUME_SWITCH_SIGNAL_LINE3 = "LINE3";

    public static final String STATUS_LOCK_KEY = "status_lock_key";

    /**
     * 批量普通号码
     */
    public static final String ABNORMAL_PHONE = "abnormal_phone_";

    /** 激活时间 */
    public static final String REDIS_TER_ACTIVE_TIME = "activeTime";

    /**车辆告警开关*/
    public static final String EXCLUDE_CELL_ID = "ter.exclude.cellId";


    /**
     * 录音合并集合
     */
    public static final String VOICE_MERGE_ZSET = "voice:merge:zset";
    /**
     * 录音合并时间
     */
    public static final String VOICE_MERGE_TIME_KEY = "voice:merge:time:%s";
    /**
     * 终端卫星模块ID
     */
    public static final String TERMINAL_SATELLITE_MODULE_ID = "satelliteId";
    /**
     * 终端卫星模块ID_VIEW
     */
    public static final String TERMINAL_SATELLITE_MODULE_ID_VIEW = "satelliteIdView";

    /**
     * 终端卫星模块ID
     */
    public static final String SATELLITE_MODULE_DEVICE_HASH_KEY = "satelliteDeviceMappingKey";


}
