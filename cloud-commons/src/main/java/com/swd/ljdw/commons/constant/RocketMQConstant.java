package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class RocketMQConstant {

    public static final String DOT = ".";
    /** 版本回退 */
    public static final String TOPIC_DELAY_FALLBACK_VERSION = "topic_delay_fallback_version";
    public static final String GROUP_DELAY_FALLBACK_VERSION = "group_delay_fallback_version";

    /** 死信队列 */
    private static final String DEAD_LETTER_EXCHANGE = "x-dead-letter-exchange";
    private static final String DEAD_LETTER_ROUTING_KEY = "x-dead-letter-routing-key";
    /** 消息TTL时间 */
    private static final String MESSAGE_TTL = "x-message-ttl";

    /** 围栏变更消息 */
    public static final String EXCHANGE_FENCE_CHANGE_ORDER = "fence_change_order";

    /** 发送 APP推送消息的队列 */
    /** 到期提醒 */
    public static final String TOPIC_EMAIL_PUSH_CAR_REMIND = "topic_email_push_car_remind";
    public static final String GROUP_EMAIL_PUSH_CAR_REMIND = "group_email_push_car_remind";
    /** 里程保养 */
    public static final String TOPIC_EMAIL_PUSH_CAR_MAINTENANCE = "topic_email_push_car_maintenance";
    public static final String GROUP_EMAIL_PUSH_CAR_MAINTENANCE = "group_email_push_car_maintenance";
    /** 邮箱验证码 */
    public static final String TOPIC_EMAIL_PUSH_CAPTCHA = "topic_email_push_captcha";
    /** 通用邮箱验证码，tag：common */
    public static final String GROUP_EMAIL_PUSH_CAPTCHA_COMMON = "group_email_push_captcha_common";
    public static final String TAG_EMAIL_PUSH_CAPTCHA_COMMON = "common";
    /** elhalcon定制邮箱验证码，tag：elhalcon */
    public static final String GROUP_EMAIL_PUSH_CAPTCHA_ELHALCON = "group_email_push_captcha_elhalcon";
    public static final String TAG_EMAIL_PUSH_CAPTCHA_ELHALCON = "elhalcon";

    /** 续费通知队列 */
    public static final String QUEUE_APP_PUSH_RENEW_MSG = "app_push_renew_msg";
    public static final String ROUTING_KEY_APP_PUSH_RENEW_MSG = "app_push_renew_msg";

    /** 监听 网关回复 定义队列并绑定exchange */
    public static final String TOPIC_ORDER_RESPONSE = "topic_order_response";
    public static final String GROUP_ORDER_RESPONSE = "group_order_response";

    /** 异步处理续费记录 add by qqh 2020-12-2 */
    public static final String TOPIC_CAR_RENEW = "topic_car_renew";
    public static final String GROUP_CAR_RENEW = "group_car_renew";

    /** 通用车辆 业务/记录 add by qqh 2021-1-25 */
    public static final String TOPIC_CAR_BUSINESS = "topic_car_business";
    public static final String GROUP_CAR_BUSINESS = "group_car_business";

    /** 异步处理导出任务 */
    public static final String TOPIC_CAR_TASK = "topic_car_task";
    public static final String GROUP_CAR_TASK = "group_car_task";

    /** C端APP-车辆导入、车辆删除 */
    public static final String TOPIC_CLIENT = "topic_client";
    public static final String TAG_CLIENT_IMPORT = "import";
    public static final String GROUP_CAR_IMPORT = "group_car_import";
    public static final String TAG_CLIENT_DELETE = "delete";
    public static final String GROUP_CAR_DELETE = "group_car_delete";

    /** C端APP-套餐赋予发货 */
    public static final String TOPIC_CLIENT_ENDOW_PACKAGE = "topic_client_endow_package";
    public static final String GROUP_CLIENT_ENDOW_PACKAGE = "group_client_endow_package";

    /** C端APP-订单15分钟未支付自动取消 */
    public static final String TOPIC_CLIENT_DELAY_ORDER_EXPIRE = "topic_client_delay_order_expire";
    public static final String GROUP_CLIENT_DELAY_ORDER_EXPIRE = "group_client_delay_order_expire";
    /**
     * C端APP-分账，C端1.3后启用
     */
    public static final String TOPIC_CLIENT_ORDER_PROFIT = "topic_client_order_profit";
    public static final String GROUP_CLIENT_ORDER_PROFIT = "group_client_order_profit";

//    public static final String QUEUE_ORDER_EXPIRE_DELAY = "order_expire_delay";
//    public static final String ROUTING_KEY_ORDER_EXPIRE_DELAY = "order.expire.relay";

    /** 设备激活队列-C端服务延长 */
    public static final String TOPIC_CLIENT_SERVICE_EXTENSION = "topic_client_service_extension";
    public static final String GROUP_CLIENT_SERVICE_EXTENSION = "group_client_service_extension";

    /** C端扣除录音余额队列 */
    public static final String TOPIC_CLIENT_VOICE_TOTAL_TIME = "topic_client_voice_total_time";
    public static final String GROUP_CLIENT_VOICE_TOTAL_TIME = "group_client_voice_total_time";

    /** 定位数据 */
    public static final String TOPIC_GATEWAY_POSITION = "topic_gateway_position";

    /** 蓝牙定位数据*/
    public static final String TOPIC_GATEWAY_POSITION_BLUETOOTH = "topic_gateway_position_bluetooth";
    public static final String GROUP_GATEWAY_POSITION_BLUETOOTH = "group_gateway_position_bluetooth";
    public static final String MERGE_QUEUE_VOICE = "merge_gateway_voice";

    public static final String GROUP_MERGE_QUEUE_VOICE = "group_merge_gateway_voice";
    public static final String MERGE_VOICE_TASK = "merge_voice_task";
    public static final String GROUP_MERGE_VOICE_TASK = "group_merge_voice_task";

    public static final String GROUP_GATEWAY_POSITION = "group_gateway_position";
    /** 手机定位队列*/
    public static final String TOPIC_CLIENT_PHONE_POSITION = "topic_client_phone_position";
    public static final String GROUP_CLIENT_PHONE_POSITION = "group_client_phone_position";
    /** 定位入库 */
    public static final String TOPIC_INSERT_POSITION = "topic_insert_position";

    /** 最后一个更新的点位批量入库MySQL */
    public static final String TOPIC_INSERT_LAST_POS_BATCH = "topic_insert_last_pos_batch";

    public static final String TOPIC_INSERT_POSITION_GROUP = "topic_insert_position_group";

    /** 日志定位数据清洗入库队列 */
    public static final String TOPIC_POS_LOG_INSERT = "topic_pos_log_insert";
    public static final String TOPIC_POS_LOG_INSERT_GROUP = "topic_pos_log_insert_group";

    /** C端业务通知 */
    public static final String TOPIC_CLIENT_SERVICE_PROVIDER = "topic_client_service_provider";
    public static final String GROUP_CLIENT_SERVICE_PROVIDER = "group_client_service_provider";

    /** C端设备服务商转移 */
    public static final String TOPIC_CLIENT_DEVICE_TRANSFER = "topic_client_device_transfer";
    public static final String GROUP_CLIENT_DEVICE_TRANSFER = "group_client_device_transfer";

    /** C端-套餐赠送订单队列 */
    public static final String TOPIC_CLIENT_PACKAGE_GIVEAWAY_ORDER_EXPIRE = "topic_client_package_giveaway_order_expire";
    public static final String GROUP_CLIENT_PACKAGE_GIVEAWAY_ORDER_EXPIRE = "group_client_package_giveaway_order_expire";

    /** C端-录音日志 */
    public static final String TOPIC_CLIENT_VOICE_LOG = "topic_client_voice_log";
    public static final String GROUP_CLIENT_VOICE_LOG = "group_client_voice_log";

    /** C端国际版-订阅国际卡C套餐 */
    public static final String TOPIC_CLIENT_SUBSCRIBE_SIM_CARD = "topic_client_subscribe_sim_card";
    public static final String GROUP_CLIENT_SUBSCRIBE_SIM_CARD = "group_client_subscribe_sim_card";

    /** C端-异步处理设备详情数据 */
    public static final String TOPIC_CLIENT_DEVICE_DETAIL = "topic_device_detail";
    public static final String GROUP_CLIENT_DEVICE_DETAIL = "group_device_detail";

    /** 录音下载任务路由键 */
    public static final String TOPIC_VOICE_DOWNLOAD_TASK = "topic_voice_download_task";
    public static final String GROUP_VOICE_DOWNLOAD_TASK = "group_voice_download_task";

    /** 报表导出任务 */
    public static final String TOPIC_EXPORT_TASK = "topic_export_task";
    public static final String GROUP_EXPORT_TASK = "group_export_task";

    /** 设备激活、上线 */
    public static final String TOPIC_TERMINAL_MSG = "topic_terminal_msg";
    public static final String GROUP_TERMINAL_MSG = "group_terminal_msg";
    /** 旧网关-设备激活、上线 */
    @Deprecated
    public static final String TER_ACTIVE_MSG_QUEUE = "ter_active_msg";
    /** 延迟指令补发 */
    public static final String TOPIC_DELAY_LETTER_COMMAND = "topic_delay_letter_command";
    public static final String GROUP_DELAY_LETTER_COMMAND = "group_delay_letter_command";

    /** 延迟队列 */
    public static final String DELAY_LETTER_PRODUCT_EXCHANGE = "delay_letter_product_exchange";
    public static final String DELAY_3SECONDS_QUEUE = "delay_3s_queue";
    public static final String DELAY_3SECONDS_ROUTING_KEY = "delay_3s_queue";
    /** 设备操作 */
    public static final String TOPIC_CAR_CHANGE = "topic_car_change";
    public static final String GROUP_CAR_CHANGE = "group_car_change";

    /** websocket操作 */
    public static final String TOPIC_WEBSOCKET_CLEAR = "topic_websocket_clear";
    public static final String GROUP_WEBSOCKET_CLEAR = "group_websocket_clear";

    public static final String DOWN_ORDER_EXCHANGE = "downOrderExchange";
    public static final String DOWN_ORDER_EXCHANGE_NAME = "down_order";
    public static final String BROADCAST_PATTERN = "broadcast";
    /** 设备状态 */
    public static final String TOPIC_GATEWAY_STATUS = "topic_gateway_status";
    public static final String GROUP_GATEWAY_STATUS = "group_gateway_status";
    /** 设备报警 */
    public static final String TOPIC_ALARM = "topic_alarm";
    public static final String GROUP_ALARM = "group_alarm";
    /** 设备报警事件 */
    public static final String EVENT_BUS_EXCHANGE = "eventBusExchange";
    public static final String EVENT_BUS_EXCHANGE_NAME = "event_bus";
    /** 设备信息（vin码） */
    public static final String TOPIC_CAR_INFO = "topic_car_info";
    public static final String TOPIC_OPEN_CAR_INFO = "topic_open_car_info";
    public static final String GROUP_CAR_INFO = "group_car_info";
    public static final String GROUP_OPEN_CAR_INFO = "group_open_car_info";
    /** 设备信息推送 */
    public static final String TOPIC_OPEN_SOURCE_CAR_INFO = "topic_open_source_car_info";
    public static final String GROUP_OPEN_SOURCE_CAR_INFO = "group_open_source_car_info";
    /** 服务拆分-通用中心-日志 */
    public static final String TOPIC_GEO_KEY_CLIENT_LOG = "topic_geo_key_client_log";
    public static final String GROUP_GEO_KEY_CLIENT_LOG = "group_geo_key_client_log";
    public static final String TOPIC_GEO_KEY_REQ_LOG = "topic_geo_key_req_log";
    public static final String GROUP_GEO_KEY_REQ_LOG = "group_geo_key_req_log";
    public static final String TOPIC_CANAL_SERVER = "topic_canal_server";
    public static final String GROUP_CANAL_SERVER = "group_canal_server";
    public static final String TOPIC_LOGIN_LOG = "topic_login_log";
    public static final String GROUP_LOGIN_LOG = "group_login_log";
    public static final String TOPIC_SYS_LOG = "topic_sys_log";
    public static final String GROUP_SYS_LOG = "group_sys_log";
    /**网关设备扫描枪*/
    public static final String TOPIC_GATEWAY_SCANNER = "topic_gateway_scanner";
    public static final String GROUP_GATEWAY_SCANNER = "group_gateway_scanner";

    /**里程归档数据*/
    public static final String TOPIC_POSITION_ARCHIVE = "topic_position_archive";
    public static final String GROUP_POSITION_ARCHIVE = "group_position_archive";

    /** 定位信息推送 */
    public static final String TOPIC_OPEN_SOURCE_LOCATION = "topic_open_source_location";
    public static final String GROUP_OPEN_SOURCE_LOCATION = "group_open_source_location";
    public static final String GROUP_OPEN_SOURCE_LOCATION_SCENE_DISPATCH = "group_open_source_location_scene_dispatch";
    /** 定位信息推送-分发渠道 */
    public static final String TOPIC_OPEN_LOCATION = "topic_open_location";
    /** 油量归档 */
    public static final String TOPIC_OIL_STAT_TASK = "topic_oil_stat_task";
    public static final String GROUP_OIL_STAT_TASK = "group_oil_stat_task";
    /** 蓝牙油量归档 */
    public static final String TOPIC_BLUETOOTH_OIL_STAT_TASK = "topic_bluetooth_oil_stat_task";
    public static final String GROUP_BLUETOOTH_OIL_STAT_TASK = "group_bluetooth_oil_stat_task";
    /** 金域医疗 */
    public static final String TAG_OPEN_LOCATION_KINGMED = "kingmed";
    public static final String GROUP_OPEN_LOCATION_KINGMED = "group_open_location_kingmed";
    /** 绿色惠联 */
    public static final String TAG_OPEN_LOCATION_HELLOGIL = "hellogil";
    public static final String GROUP_OPEN_LOCATION_HELLOGIL = "group_open_location_hellogil";
    /** 艾信网络能源 */
    public static final String TAG_OPEN_LOCATION_AISIM = "aisim";
    public static final String GROUP_OPEN_LOCATION_AISIM = "group_open_location_aisim";
    /** 台湾锐猛 */
    public static final String TAG_OPEN_LOCATION_TW_RM = "twRm";
    public static final String GROUP_OPEN_LOCATION_TW_RM = "group_open_location_twRm";
    /**定位数据双写*/
    public static final String POSITION_DOUBLE_WRITE = "position_double_write";

    /** 告警判定 */
    public static final String TOPIC_ALARM_DETERMINATION = "topic_alarm_determination";
    public static final String GROUP_ALARM_DETERMINATION = "group_alarm_determination";

    /** 蓝牙告警判定 */
    public static final String TOPIC_ALARM_DETERMINATION_BLUETOOTH = "topic_alarm_determination_bluetooth";
    public static final String GROUP_ALARM_DETERMINATION_BLUETOOTH = "group_alarm_determination_bluetooth";

    /** app推送 */
//    public static final String TOPIC_APP_PUSH_ALARM = "topic_app_push_alarm";
    public static final String GROUP_APP_PUSH_ALARM = "group_app_push_alarm";
    /** 汽车金融告警 */
    public static final String TOPIC_CARFINCE_ALARM = "topic_carfince_alarm";
    /** app推送指令结果 */
    public static final String TOPIC_APP_PUSH_ORDER_RESP = "topic_app_push_order_resp";
    public static final String GROUP_APP_PUSH_ORDER_RESP = "group_app_push_order_resp";
    /** 上下班打卡 */
    public static final String TOPIC_PUNCH_ALARM = "topic_punch_alarm";
    public static final String GROUP_PUNCH_ALARM = "group_punch_alarm";
    /** 延迟ACC关消息 */
    public static final String TOPIC_DELAY_ACC_OFF = "topic_delay_acc_off";
    public static final String GROUP_DELAY_ACC_OFF = "group_delay_acc_off";

    /** 第三方告警 */
    public static final String TOPIC_OPEN_SOURCE_ALARM = "topic_open_source_alarm";
    public static final String GROUP_OPEN_SOURCE_ALARM = "group_open_source_alarm";
    /** 第三方告警补偿 */
    public static final String TOPIC_OPEN_SOURCE_ALARM_COMPENSATION = "topic_open_source_alarm_compensation";
    public static final String GROUP_OPEN_SOURCE_ALARM_COMPENSATION = "group_open_source_alarm_compensation";
    /** 告警推送 */
//    public static final String TOPIC_EMAIL_PUSH_ALARM = "topic_email_push_alarm";
    public static final String GROUP_EMAIL_PUSH_ALARM = "group_email_push_alarm";
    /** 台湾危险车辆信息 */
    public static final String TOPIC_PUSH_TW = "topic_push_tw";
    /**
     * 消费者组:定制需求-定位消息推送台湾
     */
    public static final String CONSUMER_GROUP_TW = "group_push_tw";
    /**台湾报警推送*/
    public static final String TER_TW_PUSH_EXCHANGE_NAME = "ter_tw_push";
    public static final String TW_PUSH = "swd_ljdw_tw_push";
    /** 普通队列 */
    public static final String EXPIRE_1MIN_QUEUE = "delay_1min_queue";
    public static final String EXPIRE_5MIN_QUEUE = "delay_5min_queue";
    public static final String EXPIRE_10MIN_QUEUE = "delay_10min_queue";
    public static final String EXPIRE_30MIN_QUEUE = "delay_30min_queue";
    public static final String EXPIRE_1H_QUEUE = "delay_1h_queue";
    public static final String EXPIRE_3H_QUEUE = "delay_3h_queue";
    public static final String EXPIRE_6H_QUEUE = "delay_6h_queue";
    public static final String EXPIRE_12H_QUEUE = "delay_12h_queue";

    public static final String DELAY_30S_ACC_OFF_QUEUE_NAME = "delay_30s_acc_off_queue";

    /** 司机打卡-rfid打卡 */
    public static final String TOPIC_RFID_PUNCH = "topic_rfid_punch";
    public static final String GROUP_RFID_PUNCH = "group_rfid_punch";
    /** 统计报表-分批推送统计 */
    public static final String TOPIC_STATISTICS_ID = "topic_statistics_id";
    public static final String GROUP_ALARM_STATISTICS = "group_alarm_statistics";
    public static final String TAG_STATISTICS_ID_ALARM = "alarm";
    public static final String GROUP_STATISTICS_ID_ALARM = "group_statistics_id_alarm";
    public static final String TOPIC_STATISTICS_IMEI = "topic_statistics_imei";
    public static final String TAG_STATISTICS_IMEI_LOCATION = "location";
    public static final String GROUP_STATISTICS_IMEI_LOCATION = "group_statistics_imei_location";
    /** 邮件推送 */
    public static final String TOPIC_EMAIL_PUSH = "topic_email_push";
    public static final String GROUP_EMAIL_PUSH = "group_email_push";

    /** 绑定功能包 */
    public static final String TOPIC_FUNC_PACK_BOUND = "topic_func_pack_bound";
    /** 设备生命周期 */
    public static final String TOPIC_CAR_LIFE_CYCLE = "topic_car_life_cycle";
    public static final String GROUP_CAR_LIFE_CYCLE_ACTIVE = "group_car_life_cycle_active";
    public static final String GROUP_CAR_LIFE_CYCLE_DELETE = "group_car_life_cycle_delete";
    public static final String TAG_CAR_LIFE_CYCLE_ACTIVE = "active";
    public static final String TAG_CAR_LIFE_CYCLE_DELETE = "delete";

    /** 通用中心-app消息推送 */
    public static final String TOPIC_APP_PUSH_MSG = "topic_app_push_msg";
    public static final String GROUP_APP_PUSH_MSG = "group_app_push_msg";

    /** Saas-订单15分钟未支付自动取消 */
    public static final String TOPIC_SAAS_ORDER_EXPIRE = "topic_saas_order_expire";
    public static final String GROUP_SAAS_ORDER_EXPIRE = "group_saas_order_expire";

    /** Saas-分账 */
    public static final String TOPIC_SAAS_ORDER_PROFIT = "topic_saas_order_profit";
    public static final String GROUP_SAAS_ORDER_PROFIT = "group_saas_order_profit";

    /** Saas-分账冻结 */
    public static final String TOPIC_SAAS_ORDER_PROFIT_FREEZE = "topic_saas_order_profit_freeze";
    public static final String GROUP_SAAS_ORDER_PROFIT_FREEZE = "group_saas_order_profit_freeze";

    /** 失效预导入批次 */
    public static final String TOPIC_CAR_PREIMPORT_BATCH_DELETE = "topic_car_import_batch_delete";
    public static final String GROUP_CAR_PREIMPORT_BATCH_DELETE = "group_car_import_batch_delete";
    /** 失效预续订批次 */
    public static final String TOPIC_CAR_PREREFILL_BATCH_DELETE = "topic_car_prerefill_batch_delete";
    public static final String GROUP_CAR_PREREFILL_BATCH_DELETE = "group_car_prerefill_batch_delete";
    /** 失效预升级批次 */
    public static final String TOPIC_CAR_PREUPGRADE_BATCH_DELETE = "topic_car_preupgrade_batch_delete";
    public static final String GROUP_CAR_PREUPGRADE_BATCH_DELETE = "group_car_preupgrade_batch_delete";

    /** 长跨度定时消息 */
    public static final String TOPIC_LONG_SPAN_TIMING_MESSAGE = "topic_long_span_timing_message";
    public static final String GROUP_LONG_SPAN_TIMING_MESSAGE = "group_long_span_timing_message";

    /** 发货消息 */
    public static final String TOPIC_SHIP_MESSAGE = "topic_ship_message";
    public static final String GROUP_SHIP_MESSAGE = "group_ship_message";
    
    /** 视频云存储队列topic */
    public static final String TOPIC_VIDEO_UPLOAD = "topic_video_upload";
    
    /** 视频云存储队列group */
    public static final String GROUP_VIDEO_UPLOAD = "group_video_upload";

    public static final int BATCH_DELETE_SECONDS = 900;

    public static final String TOPIC_TAG_SEPARATOR = ":";

    /**
     * 本地缓存更新key
     */
    public static final String TOPIC_LOCAL_CACHE_UPDATE_OR_INSERT = "topic_local_cache_update_or_insert";
    public static final String GROUP_LOCAL_CACHE_UPDATE_OR_INSERT = "group_local_cache_update_or_insert";

    /* 企业表同步 */
    public static final String TOPIC_SYNC_ENTERPRISE_JOIN = "topic_sync_enterprise_join";
    public static final String GROUP_SYNC_ENTERPRISE_JOIN = "group_sync_enterprise_join_${spring.application.name}";

    /* 设备表同步 */
    public static final String TOPIC_SYNC_CAR_JOIN = "topic_sync_car_join";
    public static final String GROUP_SYNC_CAR_JOIN = "group_sync_car_join_${spring.application.name}";

    /**
     * 视频设备告警事件清洗
     */
    public static final String TOPIC_VIDEO_ALARM_DATA_CLEAN = "topic_video_alarm_data_clean";
    public static final String GROUP_VIDEO_ALARM_DATA_CLEAN = "group_video_alarm_data_clean";

    /** 超速报表归档 */
    public static final String TOPIC_SPEEDING_DETAILS_RECORD = "topic_speeding_details_record";
    public static final String GROUP_SPEEDING_DETAILS_RECORD = "group_speeding_details_record";

    /** 超速报表数据清洗 */
    public static final String TOPIC_SPEEDING_DETAILS_DATA_CLEAN = "topic_speeding_details_data_clean";
    public static final String GROUP_SPEEDING_DETAILS_DATA_CLEAN = "group_speeding_details_data_clean";

    /** lbs和wifi解析日志 */
    public static final String TOPIC_ADDRESS_PARSE = "topic_address_parse";
    public static final String GROUP_ADDRESS_PARSE = "group_address_parse";

    /**
     * 蓝牙模块 - 定位入库
     */
    public static final String TOPIC_INSERT_POSITION_BLUETOOTH = "topic_insert_position_bluetooth";
    public static final String GROUP_INSERT_POSITION_BLUETOOTH = "group_insert_position_bluetooth";

    /**
     * 蓝牙模块 - 启用状态变更
     */
    public static final String TOPIC_UPDATE_BLUETOOTH_ENABLE_STATUS = "topic_update_bluetooth_enable_status";
    public static final String GROUP_UPDATE_BLUETOOTH_ENABLE_STATUS = "group_update_bluetooth_enable_status";

    public static String getTopicOpenLocationWithTags(String tags) {
        return TOPIC_OPEN_LOCATION + TOPIC_TAG_SEPARATOR + tags;
    }

}
