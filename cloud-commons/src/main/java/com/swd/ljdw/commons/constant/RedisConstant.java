package com.swd.ljdw.commons.constant;

import com.swd.ljdw.commons.enums.BluetoothBizType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.ScanOptions;

import java.util.Arrays;
import java.util.List;

/**
 * @author zcone
 */
public class RedisConstant {
    /****************************设备相关*****************************/
    /**设备信息前缀*/
    public static final String REDIS_TER_HASH_ID_HEAD = "ter";

    public static final Integer REDIS_EXPIRE_24_HOURS = 24 * 60 * 60;

    public static final Integer REDIS_EXPIRE_1_HOURS = 60 * 60;

    public static final Integer REDIS_EXPIRE_30_MIN = 30 * 60;

    public static final Integer REDIS_EXPIRE_45_MIN = 45;
    /**设备信息前缀*/
    public static final String TERMINAL_IMEI_HEAD = "ter.";
    /**
     * 最后位置key
     * pos -> {"alarm":"87:89","altitude":68,"dir":0,"exData":"StorageFailureLocation=0,1,;VideoLossSignalChannel=1,2,3,;memoryStatus1=2;memoryStatus2=2;res=0;s=1",
     *         "exDataMap":{"res":"0","s":"1","VideoLossSignalChannel":"1,2,3,","StorageFailureLocation":"0,1,","memoryStatus1":"2","memoryStatus2":"2"},
     *         "filterValidAlarm":"","imei":"863055000020760","isStop":false,"lat":23.168695,"lon":113.434128,"longTime":1726743226000,"oldDataFlag":false,
     *         "pointDt":"1726743226000","pointType":1,"redisPointDt":"2024-09-19 10:53:46","remark":"dt=2024-09-19 10:53:45;","signalMile":0,"speed":0,
     *         "statFlag":"1","status":"5:8","stopTime":0,"terStatusFlag":false}
     * */
    public static final String REDIS_TER_LAST_POS = "pos";

    public static final String REDIS_TER_BLUETOOTH_LAST_POS = "pos_%s";

    public static String getRedisTerBluetoothLastPos(String mac, String bizType) {
        if (StringUtils.isBlank(bizType) || BluetoothBizType.isV1BizType(Integer.valueOf(bizType))) {
            // v1版本跟mac（油量、载重）
            return String.format(REDIS_TER_BLUETOOTH_LAST_POS, mac);
        }
        // v2版本跟业务类型（门磁）
        return String.format(REDIS_TER_BLUETOOTH_LAST_POS, bizType);
    }

    /**系统字典树缓存*/
    public static final String SYS_DICT_GROUP_LANG_CACHE = "dict:group:%s:%s";
    /**系统字典节点缓存*/
    public static final String SYS_DICT_CODE_LANG_CACHE = "dict:code:%s:%s";

    public static String getSysDictGroupCacheKey(String groupCode, String lang) {
        return String.format(SYS_DICT_GROUP_LANG_CACHE, groupCode, lang);
    }

    public static String getSysDictCodeCacheKey(String code, String lang) {
        return String.format(SYS_DICT_CODE_LANG_CACHE, code, lang);
    }

    public static final String REDIS_TER_TIMEZONE= "timezone";
    /**最后静止key
     * stop -> 1725336327000
     * */
    public static final String REDIS_TER_STOP = "stop";
    /**运动状态
     * run -> 0
     * */
    public static final String REDIS_TER_RUN = "run";
    /**最后报文时间
     * pkg -> 1726641835963
     * */
    public static final String REDIS_TER_LAST_PKGDT = "pkg";
    /**终端id tcar表车辆ID
     * id -> 1821743541982855168
     * */
    public static final String REDIS_TER_ID = "id";
    /**终端类型
     * machineTypeId,是否有线
     * type -> 117,0
     * */
    public static final String REDIS_TER_TYPE = "type";
    /**
     * 油量
     * oil -> {"carId":1818487763117277184,"detectMethod":0,"emptyRule":0,"fullCapacity":111,"maxResistance":111,"minResistance":11,"oilShape":1,"oilTankGrade":0}
     * */
    public static final String REDIS_TER_OIL = "oil";
    /**风控电子围栏-存储车辆数据中  riskgeo -> [1000250]*/
    public static final String REDIS_TER_CAR_FENCE = "riskgeo";
    /**副油箱开关*/
    public static final String AUXILIARY_TANK_SWITCH = "auxiliaryTankSwitch";
    /**超速报警开关关闭时间*/
    public static final String OVERSPEED_ALARM_SWITCH_OFF_TIME = "overspeedAlarmSwitchOffTime";
    /**超速报警阈值*/
    public static final String OVERSPEED_SWITCH_THRESHOLD = "overspeedThreshold";
    /**超速报警开关*/
    public static final String OVERSPEED_SWITCH = "overspeedSwitch";
    /** 用户偏好设置 */
    public static final String REDIS_USER_PREFERENCE = "userPreference";

    /**
     * 车辆告警开关
     * alarm -> [{"carId":1818487763117277184,"type":3,"isOpen":false,"value":""},
     *           {"carId":1818487763117277184,"type":4,"isOpen":false,"value":""},
     *           {"carId":1818487763117277184,"type":9,"isOpen":false,"value":""},
     *           {"carId":1818487763117277184,"type":16,"isOpen":true,"value":"1"}]
     * */
    public static final String REDIS_TER_ALARM = "alarm";
    /**
     * 设备状态key，车队使用
     * continuousState -> 4
     */
    public static final String CONTINUOUS_STATE = "continuousState";
    /**
     * 设备所在网关队列名称
     * gate -> topic_order_issue_192-168-100-85
     * */
    public static final String REDIS_TER_GATE_QUEUE = "gate";
    /**
     * 走的协议名称
     * protoName -> JT808_OBD2
     */
    public static final String REDIS_TER_PROTO_NAME = "protoName";
    /**
     *
     * continuousStateChangeTime -> 2024-09-19 10:15:55
     */
    public static final String CAR_STATE_CHANGE_TIME = "continuousStateChangeTime";

    /**
     * 激活时间，生产REDIS_TER_ACTIVE_TIME和REDIS_TER_ACTIVE_TIME_NEW都有，需要做兼容，旧B端迁移过来的的使用的是小写的
     * saas新导入的使用的是大写的
     * state -> 1
     */
    /**
     * tcar激活时间
     * ACTIVE_TIME -> 2024-07-31 13:35:11
     */
    public static final String REDIS_TER_ACTIVE_TIME = "ACTIVE_TIME";
    /** 激活时间 */
    public static final String REDIS_TER_ACTIVE_TIME_OLD = "activeTime";

    /**
     * ACC状态
     * time.acc.change -> 2024-07-31 03:24:09,1
     * */
    public static final String TIME_ACC_CHANGE = "time.acc.change";
    /**
     * 是否在线
     * online -> 1
     * */
    public static final String REDIS_TER_ONLINE = "online";
    /**
     * alarm.time -> {"89":"2024-09-19 10:52:47","8":"2024-09-18 10:19:40","83":"2024-08-08 09:01:16","87":"2024-09-19 10:49:46"}
     */
    public static final String ALARM_TIME = "alarm.time";
    /**
     * SIM卡iccid
     * iccid -> 898604C01922C1290800
     * */
    public static final String REDIS_TER_ICCID = "iccid";
    /**
     * SIM卡simNo
     * sim -> 1441207510800
     * */
    public static final String REDIS_TER_SIM = "sim";
    public static final String QUANTITY_CAR_ENT = "quantity:car:ent.";
    public static final String MONITOR_CAR_ENT = "monitor:car:ent:%s:%s";

    public static final String MONITOR_CAR_ENT_FLEET = "monitor:car:ent:fleet:";

    //设备状态变更时间，车队使用
    public static final String CONTINUOUS_STATE_CHANGE_TIME = "continuousStateChangeTime";

    public static final String BAIDU_MILEAGE_COUNT = "BaiDuMileageCount";

    /**缓存列表key*/
    public static final String REDIS_TER_MACHINEID_OFFLINE = "ter.offline";
    /**风控电子围栏*/
    public static final String REDIS_TER_CARFENCE = "riskgeo.";
    /**车队围栏*/
    public static final String REDIS_FENCE_TEAM = "team.";
    /**二押点*/
    public static final String REDIS_TER_USERFENCE = "pawngeo.";
    public static final String REDIS_TER_STOP_DB = "stopDb";
    /**车架号*/
    public static final String REDIS_TER_VIN = "vin";
    public static final String REDIS_TER_VIN_CHANGE_TIME = "vinChangeTime";
    /**远程关机假离线状态：1.是 0.否*/
    public static final String REDIS_TER_REMOTE_OFFLINE_PREFIX = "remote.offline";
    public static final String REDIS_TER_REMOTE_OFFLINE_STATUS_YES = "1";
    public static final String REDIS_TER_REMOTE_OFFLINE_STATUS_NO = "0";
    /**场景*/
    public static final String REDIS_TER_SCENE_TYPE = "SCENE";

    public static final String REDIS_TER_ONLINE_UPDATE = "online.update";

    public static final String PHONE_POSITION_STEP_NUMBER = "STEP_NUMBER";

    public static final String MONITOR_GROUP_USER = "monitor:group:ent:";

    public static final String MONITOR_CAR_OBJECTID_OBJECTYPE = "monitor:car:id:type:%s:%s";

    public static final String ALRAM_UN_READ_KEY = "alarm:un:read:%s:%s";

    public static final String IDLE_ALARM = "idle_alarm";
    public static final String IDLE_ALARM_POS = "idleAlarm";

    public static final String GATEWAY_VOICE = "voice.";
    public static final String GATEWAY_PICTURE = "picture.";

    //怠速设置时间
    public static final String IDLE_TIME = "idleTime";

    public static final String OFFLINE_SET = "gw.offline";

    public static final String PLUGGED_STATUS= "plugged.status";
    public static final String PLUGGED_STATUS_INSERT = "1";
    public static final String PLUGGED_STATUS_UNPLUGGED = "0";

    //网关数据处理缓存历史数据
    public static final String POSITION_HIS_CACHE = "pos.his.cache";

    public static final String ACC_HIS_CACHE = "acc.his.cache";

    public static final ScanOptions SCAN_100 = ScanOptions.scanOptions().count(100).build();
    public static final ScanOptions SCAN_1000 = ScanOptions.scanOptions().count(1000).build();

    // 版本回退扫描开始时间
    public static final String DELAY_FALLBACK_VERSION_MSG_DATE_TIME = "DELAY_FALLBACK_VERSION_MSG_DATE_TIME";
    public static final String REDIS_EXPERIENCE_SERIAL_NUMBER = "experience:serNum.";

    public static String BATCH_TIME = "time";

    public static String BATCH_SIZE = "size";


    /**上班打卡后，是否需要更新GPS定位，1：需要更新，0：不需要*/
    public static final String PUNCH_IN_POS_NEED_CHANGE = "punch.in.pos.need.change";


    /**车辆告警开关*/
    public static final String EXCLUDE_CELL_ID = "ter.exclude.cellId";

    /** 充电状态，-1：无效 0：初始值 1：未充电 2：交流充电中 3：直流充电中 4：充电完成 */
    public static final String CHARGING_STATUS = "charging:status";

    /***************************用户相关***********************************/
    /**用户对应的token列表*/
    public static final String REDIS_ACCOUNT_USER_TOKEN_LIST = "USER.TOKEN.LIST.";

    public static final String REDIS_TOKEN = "token.";

    public static final String REDIS_TOKEN_USER = "user.";

    public static final String REDIS_TOKEN_LANG_PREFIX = "lang:token:";

    public static final String REDIS_PAST_DUE = "past_due";

    public static final String REDIS_TOKEN_USERFIC = "userfic.";

    public static final String REDIS_TOKEN_CAR = "car.";

    public static final Integer REDIS_TOKEN_SEC = 7*24*3600;

    /** C端用户 */
    public static final String REDIS_TOKEN_CLIENT_USER = "toClientUser.";

    /**转移添加用户相关锁*/
    public static final String REDIS_USER_LOCK = "user.lock.";

    /**作为token 存储的key, 区分实体与虚拟用户*/
    public static final String REDIS_APPEND_USERFIC = "_userfic.";

    /**作为标识免登录用户的key*/
    public static final String REDIS_AUTO_LOGIN_FLAG = "auto.login.token.";
    /**作为标识免登录用户关联的商户用户*/
    public static final String REDIS_AUTO_LOGIN_USER_REL = "auto.login.user.rel";

    //设备类型数据
    public static final String REDIS_TABLE_MACHINETYPE = "tMachineType";
    /**设备推送数据*/
    @Deprecated
    public static final String REDIS_TABLE_APPPUSH = "tAppPush";

    /**
     * 设备推送数据hash表
     */
    public static final String REDIS_TABLE_APP_PUSH_HASH = "tAppPush.hash";

    /**推送规则数据*/
    public static final String REDIS_TABLE_USERMSG_PUSHRULES = "userMsgPushRules";
    /**告警开关数据*/
    public static final String REDIS_TABLE_USERCARALARM_SWITCHS = "userCarAlarmSwitchs";
    /**告警开关数据 SAAS*/
    public static final String REDIS_TABLE_USERCARALARM_SWITCHS_SAAS = "userCarAlarmSwitchsSaas";
    /**告警开关数据Redis查询*/
    public static final String REDIS_TABLE_USERCARALARM_INIT = "userCarAlarmSwitchinit";

    // 当前行程开始运动启动时间（用于计算当前行程持续时间）
    // 当前行程持续时间，最后停留点开始统计当前行程的行驶时间
    public static final String CURRENT_MILEAGE_START_TIME = "currentMileageStartTime";

    // 当前行程里程，最后停留点（静止点）开始统计当前行程的里程
    public static final String CURRENT_MILEAGE = "currentMileage";

    // 今日总启动时间：今日所有当前行程时间的总和
    public static final String TODAY_ALL_START_TIME = "fleet:todayAllStartTime:";

    // 首页增长量TOP
    public static final String LEADER_BOARD_SALE_ARCHIVE = "leaderboard:saleArchive:%s:%s:%s";

    public static String getLeaderBoardSaleArchive(Long entId, String startTime, Integer rank) {
        return String.format(LEADER_BOARD_SALE_ARCHIVE, entId, startTime, rank);
    }

    // 首页客户统计
    public static final String HOME_PAGE_CUSTOME_STATIC = "device-service:h_p_c_s:%s:%s";

    public static String getHomePageCustomerStatic(Long entId, String startTime) {
        return String.format(HOME_PAGE_CUSTOME_STATIC, entId, startTime);
    }
    /***************************指令相关***********************************/
    public static final String REMOTE_CONTROL = "cmd";

    public static final String REMOTE_CONTROL_MQMSG = "cmdMqMsg";

    /*******************************************邮箱推送相关********************/
    /**
     * 音视频列表
     */
    public static final String GATEWAY_VIDEO_LIST = "video.list.";
    
    /**
     * 缓存原始列表
     */
    public static final String GATEWAY_VIDEO_LIST_CACHE = "video.list.cache.";
    
    /**
     * 视频上传个数标记
     */
    public static final String VIDEO_UPLOAD_COUNT = "video_upload_count";

    /** 录音指令缓存（下发中和成功） */
    public static final String ORDER_VOICE = "order:voice:";

    public static int BATCH_SIZE_VALUE = 100;

    // R12L-C 登录标识key
    public static final String LOGIN_SIGN_KEY = "login_sign";

    // R12L-C 登录标识
    public static final String LOGIN_SIGN = "1";

    public static final String STATUS_LOCK_KEY = "status_lock_key";

    /***************************录音相关***********************************/

    /**手动录音的15分钟解锁*/
    public static final Integer REDIS_VOICE_EXPIRE_TIME = 10;

    //手动录音时间叠加2分钟
    public static final Integer REDIS_VOICE_EXPIRE_TIME_TO_CLIENT = 120;

    //手动录音存值
    public static final String REDIS_VOICE_MANUAL_RECORD_TIME = "manual_record_time_";

    public static final String REDIS_VOICE_LOCK = "voice_lock";

    public static final String VOICE_LIST = "voice:list:";

    public static final String CHECK_DEFAULT_FOR_VOICE = "checkDefaultForVoice";

    /***************************统计 云南边境车辆信息***********************************/
    public static final String FRONTIER_CAR = "frontier_car";


    public static final String APP_VERSION = "app_version";

    /***************************验证码相关***********************************/
    public static final String CAPTCHA_FORGET_PWD = "captcha_forget_pwd.";
    public static final String REDIS_CAPTCHA = "captcha_";
    public static final String REDIS_EMAIL_RESET_PWD= "email.reset.pwd.";

    /**邮箱验证码限流*/
    public static final String REDIS_EMAIL_LIMIT= "email.limit.";

    public static final Integer CAPTCHA_FORGET__PWD_SEC = 60*3;

    /***************************定时任务相关***********************************/
    /**运行概览归档*/
    public static final String CALC_POSITON = "calc_position";
    /**运行概览归档- 汇总*/
    public static final String CALC_POSITON_TOTAL = "calc_position_total";
    /**里程保养执行状态*/
    public static final String CAR_MAINTAIN_STATE = "car_maintain_state";
    /**在线量统计*/
    public static final String CALC_ONLINE_STATE = "calc_online_state";
    /**设备量统计*/
    public static final String CALC_SALE_STATE = "calc_sale_state";
    /**检测设备到期*/
    public static final String CALC_CAR_EXPIRED = "calc_car_expired";
    /**车辆点聚合*/
    public static final String CALC_CAR_CLUSTER = "calc_car_cluster";

    /**获取用户树*/
    public static final String CALC_USER_CLUSTER = "calc_user_cluster";

    /**首页设备分析*/
    public static final String CAR_ANALYSIS_TOTAL = "car_analysis_total";

    /**车辆状态统计，是否包含下级：1.是 0.否*/
    public static final String CAR_STAT = "car.stat";
    /**车辆状态统计，是否包含下级：1.是 0.否*/
    public static final String CAR_STATUS_STAT = "car.status.stat";
    public static final String CAR_STAT_SUB_FLAG_YES = "1";
    public static final String CAR_STAT_SUB_FLAG_NO = "0";

    /** 运维-设备详情表Core库字段数据导入\修改 */
    public static final String DEVICE_DETAIL_CORE = "device_detail_core";
    /** 运维-设备详情Client库字段更新 */
    public static final String DEVICE_DETAIL_CLIENT = "device_detail_client";

    /***************************过滤相关***********************************/
    public static final String REDIS_IDLING_USER = "idling.user";


    /***************************推送台湾相关***********************************/
    public static final String CAR_POS_PUSH_TO_TW_SER = "tw.push.";
    public static final String CAR_INFO_PUSH_TO_TW_LIST = "tw.push.car";

    public static final String PUNCH_RULE_TIME = "punch.rule.time";

    /**分享相关*/
    public static final String SHARE_TOKEN_USER = "userShare.";
    public static final String SHARE_TOKEN = "tokenShare.";
    public static final String SHARE_NO = "shareNo";
    public static final String LANG_TRANS = "tLanguageTrans";

    /**分组排序锁*/
    public static final String CAR_GROUP_SORT_LOCK = "carGroupSortLock_";

    /** 首个偷油点 */
    public static final String REDIS_TER_STEAL_OIL_POINT = "stealOilPoint";
    /**
     * 偷油已告警标记
     */
    public static final String REDIS_TER_STEAL_OIL_ALARM = "stealOilAlarm";

    /** 路径告警线路 */
    public static final String PATH_PLAN_ALARM = "pathPlanAlarm";
    /** 车辆路径告警关联 */
    public static final String CAR_PATH_PLAN_ALARM = "carPathPlanAlarm_";
    /** 已触发断电告警，有这个field就是已触发 */
    public static final String REDIS_BATTERY_BREAK_OCCUR = "batteryBreakOccur";
    /** 已触发低电告警，有这个field就是已触发 */
    public static final String REDIS_POWER_LACK_OCCUR = "powerLackOccur";

    public static final String Order = "gw.order.";
    
    public static final String Order_Video = "gw.order.video.";
    public static final String OrderControl = "gw.order.control.";
    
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

    /** 自定义开关信号线类型 */
    public static final String CONSUME_SWITCH_SIGNAL = "consumeSwitchSignal";
    public static final String CONSUME_SWITCH_SIGNAL_DOOR = "DOOR";
    public static final String CONSUME_SWITCH_SIGNAL_AC = "AC";
    public static final String CONSUME_SWITCH_SIGNAL_LINE1 = "LINE1";
    public static final String CONSUME_SWITCH_SIGNAL_LINE2 = "LINE2";
    public static final String CONSUME_SWITCH_SIGNAL_LINE3 = "LINE3";

    /**哈高相关*/
    public static final String HAGAO_IMEI = "hagao.imei.";

    public static final String ANALYSIS_USER = "analysis_user";


    /***************************** 对外开放api专用key：scene.imei.公司 *************************/
    /** 场景缓存键前缀 */
    public static final String SCENE = "scene";

    public static final String IMEI = "imei";
    /**哈高*/
    public static final String HaGao = "hagao";
    /**金域医学*/
    public static final String KingMed = "kingmed";

    /*********************** 汽车金融相关 ********************************/
    /** 汽车金融imei列表 */
    public static final String CAR_FINANCE_IMEI_SET = "carfince:imei:set";
    /** 公有围栏id列表 */
    public static final String CAR_FINANCE_PUBLIC_FENCE_SET = "fence:public:set";


    public static final String MAP_STATUS = "map_status";


    /*********************** GeoKey ********************************/
    public static final String GEG_KEY = "geo_key.";

    /*********************** C端相关 ********************************/
    /** 发送短信的手机号码 */
    public static final String PHONE = "phone";
    /** 发送短信的UUID */
    public static final String SMS_UUID = "smsUuid";
    /** 发送短信次数 */
    public static final String SMS_SEND_COUNT = "smsSendCount";
    /** 绑定设备关联用户，用于告警开关和推送 */
    public static final String USER_BOUND_CAR = "toC:userCarBound";
    /** 发送验证码邮箱 */
    public static final String EMAIL = "email";
    /** 发送验证码邮箱UUID */
    public static final String EMAIL_UUID = "emailUuid";
    /** 订单分账上锁 */
    public static final String ORDER_PROFIT_LOCK = "order.profit.lock.";
    /* 重复请求锁 */
    public static final String COMMON_REPEAT_REQUEST_LOCK = "commonRepeatRequestLock:";

    /** 未激活设备imei集合 */
    public static final String TO_CLIENT_NOT_ACTIVE_IMEI_SET = "toC:notActiveImeis";

    /** C端设备头信息 */
    public static final String CLIENT_HASH_ID_HEAD = "client";

    /**
     * 好友关联服务购买套餐人数及头像相关
     */
    public static final String PURCHASED_USER_ICON_AND_COUNT = "toC:purchasedUserIconAndCount";
    /**
     * 虚拟用户数量
     */
    public static final String USER_COUNT = "count";
    public static final String ICON_LIST = "iconList";
    /**
     * 实际用户数量
     */
    public static final String USER_COUNT_REAL = "realCount";
    /** 手机定位 */
    public static final String PHONE_POSITION_STATUS_CHANGE_ZSET = "PP:STATUS:CHANGE:";
    public static final String PHONE_POSITION_SAVE_DATA = "PP:SAVE:POSITION";
    public static final String PHONE_OFFLINE_ZSET = "PHONE:OFFLINE:ZSET";
    /**
     * 步数
     */
    public static final String STEP_NUMBER = "STEP_NUMBER";
    /**
     * 场景：1：手机、2：人员/宠物、3：牛羊、4：车载有线、5：车载无线
     */
    public static final String SCENE_TYPE = "sceneType";

    /**
     * C端保存被挤下线的token信息
     */
    public static final String REDIS_CLIENT_INVALID_TOKEN ="toClientUserInvalidToken.";

    /**
     * C端最后登录时间key
     */
    public static final String LAST_LOGIN_TIME ="lastLoginTime";


    public static final String FRIEND_CONNECTION_PACKAGE_EXPIRE_LOCK = "toC:friendConnectionPackageExpireLock";

    public static final String TODAY_MILEAGE_PREFIX = "today:mileage:";

    /**运行概览归档- 汇总*/
    public static final String CALC_DRIVING_ANALYSIS_TOTAL = "calc_driving_analysis_total";

    public static final String WITHDRAW_LOCK_PREFIX = "withdrawLock:";
    public static final String SERVICEPROVIDER_GIFTPACKAGE = "giftPackage";
    public static final String DEVICE_COUNT = "deviceCount";
    public static final String TOTAL_GIFT_COUNT = "totalGiftCount";
    public static final String REMAIN_GIFT_COUNT = "remainGiftCount";

    /**
     * c端活动
     */
    /** */
    public static final String ACTIVITY = "client.activity";
    /** 用户是否开启活动 0：未开启 1.已开启*/
    public static final String WARM_UP_START = "warmUpStart";
    /** 用户是否不再提示活动弹窗 0：不是 1.是*/
    public static final String WARM_UP_CLOSE_ACTIVITY_WINDOW = "warmUpCloseActivityWindow";
    /** 用户活动期间最后一次打开App时间*/
    public static final String WARM_UP_OPEN_APP_TIME = "warmUpOpenAppTime";
    /** 用户是否弹过过期弹窗 0.否 1.是*/
    public static final String WARM_UP_EXPIRE_WINDOW = "warmUpExpireWindow";
    /** 用户活动到期时间*/
    public static final String WARM_UP_EXPIRE_TIME = "warmUpExpireTime";
    /** 用户开启活动时间*/
    public static final String WARM_UP_START_TIME = "warmUpStartTime";
    /** 活动标签消失时间*/
    public static final String WARM_UP_NO_DISPLAY_LABEL_TIME = "warmUpNoDisplayLabelTime";
    /** 活动群体 1.老用户 2.活动受邀用户*/
    public static final String WARM_UP_USER_TYPE = "warmUpUserType";
    /** C端埋点统计 */
    public static final String CLIENT_STAT_COUNT = "client:statCount";
    /** 活动点击 */
    public static final String ACTIVITY_POINT = "activityPoint";
    /** H5页面点击 */
    public static final String H5_POINT = "H5Point";
    /** 首页-亲友守护点击 */
    public static final String HOME_PAGE_RELATIVE_PROTECTION_POINT = "homePageRelativeProtectionPoint";
    /** 我的-亲友守护点击 */
    public static final String MYSELF_PAGE_RELATIVE_PROTECTION_POINT = "myselfPageRelativeProtectionPoint";
    /** 邀请好友按钮点击 */
    public static final String INVITE_FRIEND_POINT = "inviteFriendPoint";
    /** 邀请次数 */
    public static final String INVITATION_COUNT = "invitationCount";
    /** 接受邀请次数 */
    public static final String ACCEPT_INVITATION_COUNT = "acceptInvitationCount";
    /** 老用户-购买次数 */
    public static final String OLD_CUSTOMER_PAY_COUNT = "oldCustomerPayCount";
    /** 老用户-购买总额 */
    public static final String OLD_CUSTOMER_PAY_TOTAL_AMOUNT = "oldCustomerPayTotalAmount";
    /** 受邀用户-购买次数 */
    public static final String INVITED_CUSTOMER_PAY_COUNT = "invitedCustomerPayCount";
    /** 受邀用户-购买总额 */
    public static final String INVITED_CUSTOMER_PAY_TOTAL_AMOUNT = "invitedCustomerPayTotalAmount";
    /** 埋点分布式锁 */
    public static final String BURIED_POINT_LOCK = "buriedPointLock";
    /** 系统消息分布式锁 */
    public static final String SYSTEM_MESSAGE_LOCK = "SystemMessageJobLock";
    /** c端首页轮询指令接口缓存 */
    public static final String CLIENT_INSTRUCTION_PREFIX = "client:instruction:";

    /*********************** 视频相关 ********************************/
    /** 设备推流状态redis的key */
    public static final String PULL_INFO = "pull_info_";
    /** 设备正在推流的通道信息 */
    public static final String PUSH_ON_INFO = "push_on_info_";
    /** 是否下发关闭控制。 */
    public static final String PULL_INFO_CONTROL = "pull_info_control";
    /** 设备通道信息 */
    public static final String machineChannelInfo = "MachineChannelInfo";
    /** 设备通道信息 */
    public static final String machineChannelInfoV2 = "MachineChannelInfoV2";
    /** 流媒体服务信息 */
    public static final String REDIS_MEDIA_INFO = "video:mediaInfo:";
    /** Redis过期时间：30天 */
    public static final Integer REDIS_EXPIRE_30_DAYS = 30 * 24 * 60 * 60;

    /*********************** 服务拆分相关 ********************************/
    /** 服务拆分-分布式锁-设备服务 */
    public static final String DEVICE_LOCK_ADD = "device:lock:add:";
    /** 服务拆分-分布式锁-用户服务 */
    public static final String USER_LOCK_ADD = "user:lock:add:";

    /** 服务拆分-翻译工程 */
    public static final String REDIS_TRANSLATION_LANG_TEMPLATE = "translate:type:%s:lang:%s";

    public static final String LOCATION_IMEI_POSITION = "location:";
    public static final String ALARM_IMEI_POSITION = "alarm:";
    public static final String REDIS_TER_LOCATION_LAST_POS = "pos:";

    /** 场景缓存键前缀 */
    public static final String SCENE_KEY_PREFIX = "scene";

    public static final String SCENE_KINGMED = "kingmed";

    public static final String SCENE_HELLOGIL = "hellogil";

    public static final String SCENE_AISIM = "aisim";

    public static final String SCENE_KINGMED_FROM_DATE = "from_date";
    public static final String SCENE_KINGMED_FROM_PROVINCE = "from_province";

    public static final String TERMINAL_ORDER_SUPPORT = "terminal.order.support";

    /** 设备功能 */
    public static final String CAR_FUNC = "car:%s";

    public static String getCarFuncKey(Long carId) {
        return String.format(CAR_FUNC, carId);
    }

    /** 角色菜单权限 */
    public static final String ROLE_MENU = "role:%s:%s";

    public static String getRoleMenuKey(Long roleId, Integer menuBusiness) {
        return String.format(ROLE_MENU, roleId, menuBusiness);
    }

    /*********************** SAAS业务相关 ********************************/
    /** saas订单发货失败key */
    public static final String SAAS_ORDER_SHIP_ERROR = "saas:order:ship:error:";
    /** saas-订单发货锁 */
    public static final String SAAS_ORDER_SHIP_LOCK = "saas:order:ship:lock:";
    /** saas-订单分账锁 */
    public static final String SAAS_ORDER_PROFIT_LOCK = "saas:order:profit:lock:";
    /** saas-订单分账账户操作锁 */
    public static final String SAAS_ORDER_PROFIT_ACCOUNT_LOCK = "saas:order:profit:account:lock:";
    /** saas-订单分账解冻操作锁 */
    public static final String SAAS_ORDER_PROFIT_UNFREEZE_LOCK = "saas:order:profit:unfreeze:lock:";
    /** saas-订单分账解冻发送MQ重试锁 */
    public static final String SAAS_ORDER_PROFIT_FREEZE_RETRY_LOCK = "saas:order:profit:freeze:retry:lock";
    /** saas-订单分账解冻重试锁 */
    public static final String SAAS_ORDER_PROFIT_UNFREEZE_RETRY_LOCK = "saas:order:profit:unfreeze:retry:lock";
    /** saas-待支付订单详情 */
    public static final String SAAS_ORDER_DETAIL_KEY = "saas:order:detail:";
    /** 企业下所有直属设备数量 */
    public static final String ENT_ALL_DEVICE_KEY = "saas_sub_device_count";
    /**
     * 企业下所有子企业(不包含自己)
     */
    public static final String ENT_ALL_ENTERPRISE_KEY = "saas_all_entIds_enterpriseId_";
    /**
     * 企业下直属子企业
     */
    public static final String ENT_SUB_ENTERPRISE_KEY = "saas_sub_entIds_enterpriseId_";
    /** saas-企业下所有部门 */
    public static final String ENT_DEPTIDS_KEY = "saas_deptIds_enterpriseId_";
    /** saas-部门下所有子部门 */
    public static final String DEPT_ALL_DEPT_KEY = "saas_all_deptIds_deptId_";
    /** saas-部门下直属部门 */
    public static final String DEPT_SUB_DEPT_KEY = "saas_sub_deptIds_deptId_";
    /** saas-版本绑定的功能集 */
    public static final String VERSION_FUNS_KEY = "saas_funcIds_versionId_";
    /** saas-设备绑定的版本 */
    public static final String DEVICE_VERSION_KEY = "saas_versionId_deviceId_";
    /**
     * 权限相关
     * 角色绑定的菜单权限 saas_menuIds_roleId_角色id:[set]
     * 所有的菜单（需要校验的菜单url） saas_menu_all:[{menuId,url,type}]
     * 所有的功能库（需要校验的url）saas_urls_function_all:[{funcId,url,rule}}]
     */
    public static final String SAAS_MENU_ROLE = "saas_menuIds_roleId_";
    public static final String SAAS_MENU_ALL = "saas_menu_all";
    public static final String SAAS_URLS_FUNCTION_ALL = "saas_urls_function_all";
    /**
     * SaaS B端功能库所有记录缓存
     */
    public static final String SAAS_TOB_FUNCTION_ALL = "SAAS_TOB_FUNCTION_ALL";

    /**
     * 失效的token缓存：
     * key是：SAAS_INVALIDATE_TOKEN_KEY+userId
     * value是：当前employee操作的时间，对应数据库t_employee表的update_time或当前系统时间
     * 设置过期时间：取当前生成jwt的过期时间作为缓存的过期时间 {@link com.swd.ljdw.commons.util.JwtUtil#JWT_TTL_DATE}
     */
    public static final String SAAS_INVALIDATE_TOKEN_KEY = "saas_invalidate_token_";

    public static final String SAAS_TMP_INVALIDATE_TOKEN_KEY = "saas_tmp_invalidate_token_key";

    /**
     * token过期临时key的过去时间：30s
     */
    public static final Integer SAAS_TMP_INVALIDATE_TOKEN_EXPIRE_TIME = 10;

    /**
     * 监管员，定位监控，车辆数量
     */
    public static final String FIC_MONITOR_CAR_STATUS_COUNT = "fic_monitor:car:status:count:";

    public static final String FIC_MONITOR_CARS_COUNT = "fic_monitor:cars:count:";

    public static final String FIC_MONITOR_CAR_USER = "fic_monitor:car:user:";

    /**
     * 首页-型号统计，第一个参数：entId，第二个参数：是否包含下级
     */
    public static final String MACHINE_TYPE_COUNT_CACHE = "machineTypeCount:%s:%s";

    /**
     * 首页-客户数量统计统计
     */
    public static final String CUSTOMER_OVERVIEW_KEY = "customer_overview:";

    /**
     * 设备开启的蓝牙模块缓存
     */
    public static final String DEVICE_ENABLE_BLUETOOTH = "device:bluetooth:enable:%s";

    /**
     * 开门超时报警
     */
    public static final String FIELD_DOOR_OPEN_TIMEOUT_ALARM_FLAG = "doorOpenTimeout_";

    /**
     * 非法开门报警
     */
    public static final String FIELD_ILLEGAL_DOOR_OPEN_ALARM_FLAG = "illegalDoorOpenOpen_";

    public static String getDeviceEnableBluetoothKey(String imei) {
        return String.format(DEVICE_ENABLE_BLUETOOTH, imei);
    }

    public static String getMachineTypeCountCacheKey(Long entId, boolean includeSub) {
        return String.format(MACHINE_TYPE_COUNT_CACHE, entId, includeSub);
    }

    public static String getTranslationLangKey(String type, String lang) {
        return String.format(REDIS_TRANSLATION_LANG_TEMPLATE, type, lang);
    }

    public static String getTerHashId(String imei) {
        return String.format("%s.%s", RedisConstant.REDIS_TER_HASH_ID_HEAD, imei);
    }

    public static String getBluetoothTerKey(String imei) {
        return String.format("%s.%s", RedisConstant.REDIS_TER_BLUETOOTH_KEY, imei);
    }

    @Deprecated
    public static String getAppPushId(Integer typeId, Long id) {
        return String.format("%s.%d#%d", REDIS_TABLE_APPPUSH, typeId, id);
    }

    /**
     * 设备推送数据hash表 key
     */
    public static String getAppPushHashId (Integer fkTypeId, Long fkId) {
        return String.format("%s.%d#%d", REDIS_TABLE_APP_PUSH_HASH, fkTypeId, fkId);
    }


    public static String getUserCarAlarmHashId(Integer fkIdType, Long fkId) {
        return String.format("%s.%d#%d", REDIS_TABLE_USERCARALARM_SWITCHS, fkIdType, fkId);
    }

    public static String getKingmedSceneKey(String imei) {
        return String.format("%s.%s.%s", SCENE_KEY_PREFIX, imei, SCENE_KINGMED);
    }

    public static String getHellogilSceneKey(String imei) {
        return String.format("%s.%s.%s", SCENE_KEY_PREFIX, imei, SCENE_HELLOGIL);
    }

    public static String getAisimSceneKey(String imei) {
        return String.format("%s.%s.%s", SCENE_KEY_PREFIX, imei, SCENE_AISIM);
    }

    public static String getSmsCodeKey(String phone) {
        return String.format("%s:%s", "phone", phone);
    }

    public static String getSmsUuidKey(String uuid, String phone) {
        return String.format("%s:%s:%s", "smsUuid", phone, uuid);
    }

    public static String getSmsCodeCountKey(String yearMonthDay, String phone) {
        return String.format("%s:%s:%s", "smsSendCount", yearMonthDay, phone);
    }

    public static String getUserBoundCarKey(Long carId) {
        return String.format("%s:%s", "toC:userCarBound", carId);
    }

    public static String getEmailCodeKey(String email) {
        return String.format("%s:%s", "email", email);
    }

    public static String getEmailUuidKey(String email, String uuid) {
        return String.format("%s:%s:%s", "emailUuid", email, uuid);
    }
    public static String getUserMsgPushRulesField(Integer fkIdType, Long fkId) {
        return String.format("%s:%s", fkIdType, fkId);
    }

    public static String getSassMenuRoleKey(Long roleId) {
        return String.format("%s%s", SAAS_MENU_ROLE, roleId);
    }

    public static String getSassMenuAllKey() {
        return SAAS_MENU_ALL;
    }
    
    public static String getSassEntTreeKey(Long entId) {
        return QUANTITY_CAR_ENT + entId;
    }

    public static String getSassUrlsFunctionAllKey() {
        return SAAS_URLS_FUNCTION_ALL;
    }

    public static String getEntAllEnterpriseKey(Long entId) {
        return ENT_ALL_ENTERPRISE_KEY + entId;
    }

    public static String getEntSubEnterpriseKey(Long entId) {
        return ENT_SUB_ENTERPRISE_KEY + entId;
    }

    public static String getEntDeptIdsKey(Long entId) {
        return ENT_DEPTIDS_KEY + entId;
    }

    public static String getDeptAllDeptKey(Long deptId) {
        return DEPT_ALL_DEPT_KEY + deptId;
    }

    public static String getDeptSubDeptKey(Long deptId) {
        return DEPT_SUB_DEPT_KEY + deptId;
    }

    public static String getShareNoKey(String shareNo) {
        return SHARE_NO + "." + shareNo;
    }

    public static String getCarIDAndTypeKey(Long objectId, Integer objectType) {
        return String.format(MONITOR_CAR_OBJECTID_OBJECTYPE, objectId, objectType);
    }

    public static String getAlarmUnReadKey(Long fkId, Integer fkIdType) {
        return String.format(ALRAM_UN_READ_KEY, fkId, fkIdType);
    }

    //=======================================子标签相关================================================
    /**
     * 子标签储存前缀
     */
    public static final String LABEL_HEAD = "lab.";
    /**
     * 子标签点位历史数据
     */
    public static final String LABEL_POINT = "labelPoint";
    /**
     * 子标签数据库id
     */
    public static final String LABEL_ID = "labelId";
    public static final String LABEL_ALARM_HEAD = "labelAlarm.";
    /**主设备温度报警前缀*/
    public static final String TEMP_ALARM_HEAD = "tempAlarm.";
    /**设备绑定子标签关系前缀*/
    public static final String LABEL_LINKED_HEAD = "labelLink.";
    /**子标签开关设置前缀*/
    public static final String LABEL_ALARM_SWITCH_HEAD = "labelAlarmSwitch";
    /** 子标签高温开关 */
    public static final String LABEL_HIGH_TEMPERATURE_SWITCH = "highTempAlarmSwitch";
    /** 子标签低温开关 */
    public static final String LABEL_LOW_TEMPERATURE_SWITCH = "lowTempAlarmSwitch";
    /** 子标签低温开关 */
    public static final String LABEL_HUMIDITY_SWITCH = "humidity";
    /**
     * 子标签报警起始时间
     */
    public static final String LABEL_OVER_START_TIME = "labelOverStartTime";
    /**
     * 子标签已报警标记
     */
    public static final String LABEL_ALARM_FLAG = "labelAlarmFlag";
    /**
     * 子标签报警起始点标记id
     */
    public static final String LABEL_START_ID_FLAG = "dataId";
    /**
     * 主设备报警起始时间
     */
    public static final String TEMP_OVER_START_TIME = "tempOverStartTime";
    /**
     * 主设备已报警标记
     */
    public static final String TEMP_ALARM_FLAG = "tempAlarmFlag";
    /**
     * 主设备起始点标记id
     */
    public static final String TEMP_ID_FLAG = "tempAlarmId";

    public static final String ORDER_TRANSLATION_CODE = "translation:type:cmd";

    /**车队设备缓存**/
    public static final String FLEET_CAR_IMEI_CACHE_KEY = "fleet:car:imeis";

    /**
     * 文莱车队设备imei
     */
    public static final String BRUNEI_FLEET_CAR_IMEI_LOCAL_CACHE_KEY = "fleet:brunei:car";

    /**
     * 台湾锐猛设备imei缓存key
     */
    public static final String TW_RM_CAR_IMEI_CACHE_KEY = "twrm:car:imeis";

    //最后一次点位的时间
    public static final String LAST_POST_TIME = "lastPostTime";

    public static final String LAST_POSITION = "lastPosition";

    public static final List<Object> LAST_POS_AND_TIME = Arrays.asList(LAST_POST_TIME,LAST_POSITION);

    public static final String PAY_LOCK = "function:p_l:%s";

    /**
     * 组织树并发控制key
     */
    public static final String CHILDREN_STRUCT_LOCK = "user-service:c_s_l";

    // 低油报警信息缓存key
    public static final String INSUFFICIENT_OIL_KEY = "oil:insufficient.";
    // 低油开始时间标记
    public static final String INSUFFICIENT_OIL_START_TIME = "lowOilStartTime";
    // 低油报警已触发标记
    public static final String INSUFFICIENT_OIL_ALARM_TAG = "alarmAlready";

    /**
     * 海外解析LBS定位和WIFI定位的imei集合
     */
    public static final String LBS_AND_WIFI_ABROAD_IMEI_SET_KEY = "lbs:and:wifi:abroad:imei:set";

    public static final String VOICE_MERGE_ZSET = "voice:merge:zset";
    public static final String MERGE_VOICE_PREFIX = "voice:merge:list";
    public static final String MERGE_VOICE_CONFIG_PREFIX = "voice:merge:config:";
    public static final String MERGE_VOICE_SESSION_COLLECTION_PREFIX = "voice:merge:sessionCollection:%s";
    public static final String MERGE_VOICE_LIST_SESSION_ID_PREFIX = "voice:merge:list:%s:sessionId:%s";
    
    /**
     * 免登录需求的token过期时间：单位-s
     */
    public static final long AUTO_LOGIN_TOKEN_EXPIRE_TIME = 10L;
    /**
     * 限制同一台设备单个通道每天调用次数
     */
    public static final String VIDEO_AS_SAME_TIME = "video:sametime:";
    /**
     * 限制同一台设备单个通道调用时长
     */
    public static final String VIDEO_OPEN_API_PLAYING = "video:playtime:";
    /**
     * 存放video:playtime:*的集合
     */
    public static final String VIDEO_OPEN_API_PLAYING_SETS = "videoPlayTimeSets";
    /**
     * Hash key:密钥 value:userId
     */
    public static final String VIDEO_OPEN_KEY = "video:open:key";


    public static final String SHIP_IMPORT_LOG_KEY = "device-service:s_i_l_k:%s";
    /**
     * 载重配置
     */
    public static final String REDIS_TER_HEAVY_DUTY_CONFIG = "heavyDutyConfig";

    /**
     * 点名缓存key
     */
    public static final String REDIS_ROLL_CALL_COMMAND_HASH_ID_HEAD = "rollCallCommand";

    /**
     * 延迟告警队列key,按照告警类型、设备型号分片， delay_alarm:告警类型:设备型号
     */
    public static final String DELAY_ALARM_QUEUE_KEY = "delay_alarm:";

    /**
     * 首页设备统计缓存
     */
    public static final String HOME_PAGE_DEVICE_STATIC = "device-service:h_p_d_s:%s:%s";

    /**
     * app首页设备统计缓存
     */
    public static final String APP_HOME_PAGE_DEVICE_STATIC = "device-service:a_h_p_d_s:%s";

    public static final String REDIS_TER_BLUETOOTH_KEY = "ter.bluetooth";

    /**
     * mac to bizType
     */
    public static final String REDIS_TER_BLUETOOTH_MODULE = "module";

    public static final String REDIS_TER_BLUETOOTH_STATUS = "bluetoothStatus_%s";

    public static final String SENTINEL_CALL_TOTAL = "sentinel_call:user:%s:interface:%s";
    /**
     * 终端卫星模块ID_VIEW
     */
    public static final String TERMINAL_SATELLITE_MODULE_ID_VIEW = "satelliteIdView";


    public static final String POS_LOG_INSERT_IMEI_KEY = "pos_log_insert_imei:";
    /**
     * 十个分key 下标索引 0-9（ent_id维度）
     */
    public static final String SENTINEL_CALL_TOTAL_LIST = "sentinel_call:user:total:interface:%s";
    public static final int SENTINEL_CALL_TOTAL_NUM = 10;

    public static String getRedisTerBluetoothStatus(BluetoothBizType bizType) {
        return String.format(REDIS_TER_BLUETOOTH_STATUS, bizType.getType());
    }

    public static final String RATE_LIMIT_ADVANCED_SLIDING_WINDOW_RECORD_KEY = "rate_limit:advanced_sliding_window:record:{%s}";
    public static final String RATE_LIMIT_ADVANCED_SLIDING_WINDOW_BAN_UNTIL_KEY = "rate_limit:advanced_sliding_window:ban_until:{%s}";
    public static final String RATE_LIMIT_ADVANCED_SLIDING_WINDOW_BAN_LEVEL_KEY = "rate_limit:advanced_sliding_window:ban_level:{%s}";
    public static final String RATE_LIMIT_ADVANCED_SLIDING_WINDOW_LAST_VIOLATION_KEY = "rate_limit:advanced_sliding_window:last_violation:{%s}";

    public static String getRateLimitAdvancedSlidingWindowRecordKey(String key) {
        return String.format(RATE_LIMIT_ADVANCED_SLIDING_WINDOW_RECORD_KEY, key);
    }
    public static String getRateLimitAdvancedSlidingWindowBanUntilKey(String key) {
        return String.format(RATE_LIMIT_ADVANCED_SLIDING_WINDOW_BAN_UNTIL_KEY, key);
    }
    public static String getRateLimitAdvancedSlidingWindowBanLevelKey(String key) {
        return String.format(RATE_LIMIT_ADVANCED_SLIDING_WINDOW_BAN_LEVEL_KEY, key);
    }
    public static String getRateLimitAdvancedSlidingWindowLastViolationKey(String key) {
        return String.format(RATE_LIMIT_ADVANCED_SLIDING_WINDOW_LAST_VIOLATION_KEY, key);
    }
    /**
     * 视频设备，回放日历，月份缓存
     */
    public static final String CALENDAR_CAR_MONTH_REPLAY_LIST = "multimedia:calendar:monthReplayList:%s_%s";

    public static String getCalendarCarMonthReplayListKey(String imei, String month) {
        return String.format(CALENDAR_CAR_MONTH_REPLAY_LIST, imei, month);
    }

    public static String getMachineChannelInfoKey(String machineType, Integer channelType) {
        return machineType +"_"+ channelType;
    }



}
