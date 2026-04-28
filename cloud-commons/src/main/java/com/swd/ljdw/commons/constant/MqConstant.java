package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class MqConstant {
    public static final String DOT = ".";

    /** 死信队列 */
    private static final String DEAD_LETTER_EXCHANGE = "x-dead-letter-exchange";
    private static final String DEAD_LETTER_ROUTING_KEY = "x-dead-letter-routing-key";
    /** 消息TTL时间 */
    private static final String MESSAGE_TTL = "x-message-ttl";

    /** 发送 向网关广播信息变更 */
    @Deprecated
    public static final String EXCHANGE_DOWN_ORDER = "down_order";

    /** 围栏变更消息 */
    public static final String EXCHANGE_FENCE_CHANGE_ORDER = "fence_change_order";

    /** 发送 APP推送消息的队列 */
    public static final String EXCHANGE_SWD_LJDW_APP_PUSH = "swd_ljdw_app_push";
    public static final String QUEUE_APP_PUSH_MSG = "app_push_msg";
    public static final String ROUTING_KEY_APP_PUSH_MSG = "app_push_msg";
    public static final String APP_PUSH = "app_push";
    /** 续费通知队列 */
    public static final String QUEUE_APP_PUSH_RENEW_MSG = "app_push_renew_msg";
    public static final String ROUTING_KEY_APP_PUSH_RENEW_MSG = "app_push_renew_msg";

    /** 监听 网关回复 定义队列并绑定exchange */
    public static final String EXCHANGE_UP_ORDER = "up_order";
    public static final String ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01 = "swd_ljdw_web_client_01";

    /** 平台通知 设备过期统计Mq 2020-11-16 */
    @Deprecated
    public static final String EXCHANGE_SWD_LJDW_PLATFORM_EXPIRE = "swd_ljdw_platform_expire";
    @Deprecated
    public static final String QUEUE_CAR_EXPIRE_NOTICE = "car_expire_notice";
    @Deprecated
    public static final String ROUTING_KEY_CAR_EXPIRE_NOTICE = "car_expire_notice";
    /** 动态更新车辆过期天数队列 2020-11-17 */
    @Deprecated
    public static final String QUEUE_CAR_EXPIRE_DYNAMIC_UPDATE = "car_expire_dynamic_update";
    @Deprecated
    public static final String ROUTING_KEY_CAR_EXPIRE_DYNAMIC_UPDATE = "car_expire_dynamic_update";

    /** 异步处理续费记录 add by qqh 2020-12-2 */
    public static final String EXCHANGE_SWD_LJDW_CAR_RENEW = "swd_ljdw_car_renew";
    public static final String QUEUE_CAR_RENEW = "car_renew";
    public static final String ROUTING_KEY_CAR_RENEW = "car_renew";

    /** 通用车辆 业务/记录 add by qqh 2021-1-25 */
    public static final String EXCHANGE_SWD_LJDW_CAR_BUSINESS = "swd_ljdw_car_business";
    public static final String QUEUE_CAR_BUSINESS = "car_business";
    public static final String ROUTING_KEY_CAR_BUSINESS = "car_business";

    /** 异步处理导出任务 */
    public static final String EXCHANGE_SWD_LJDW_CAR_TASK = "swd_ljdw_car_task";
    public static final String QUEUE_CAR_TASK = "car_task";
    public static final String ROUTING_KEY_CAR_TASK = "car_task";

    /** C端APP-车辆导入时添加服务信息和功能和记录 */
    public static final String EXCHANGE_SWD_LJDW_TO_CLIENT = "swd_ljdw_to_client";
    public static final String QUEUE_TO_CLIENT_CAR_IMPORT = "to_client_car_import";
    public static final String ROUTING_KEY_TO_CLIENT_CAR_IMPORT = "to_client_car_import";

    /** C端APP-套餐赋予发货 */
    public static final String EXCHANGE_SWD_LJDW_ENDOW_PACKAGE = "swd_ljdw_endow_package";
    public static final String QUEUE_TO_CLIENT_ENDOW_PACKAGE = "to_client_endow_package";
    public static final String ROUTING_KEY_TO_CLIENT_ENDOW_PACKAGE = "to_client_endow_package";

    /**
     * C端v1.3废弃
     */
    @Deprecated
    public static final String QUEUE_TO_CLIENT_CAR_FUNCTION = "to_client_car_function";
    /**
     * C端v1.3废弃
     */
    @Deprecated
    public static final String ROUTING_KEY_TO_CLIENT_CAR_FUNCTION = "to_client_car_function";
    /** C端APP-车辆删除 */
    public static final String QUEUE_TO_CLIENT_CAR_DELETE = "to_client_car_delete";
    public static final String ROUTING_KEY_TO_CLIENT_CAR_DELETE = "to_client_car_delete";

    /** C端APP-订单15分钟未支付自动取消 */
    public static final String EXCHANGE_SWD_LJDW_TO_CLIENT_ORDER_EXPIRE = "swd_ljdw_to_client_order_expire";

    public static final String QUEUE_ORDER_EXPIRE = "order_expire";

    public static final String ROUTING_KEY_ORDER_EXPIRE = "order.expire.normal";
    /**
     * C端1.3后启用
     */
    public static final String QUEUE_ORDER_PROFIT = "order_profit";
    /**
     * C端1.3后启用
     */
    public static final String ROUTING_KEY_ORDER_PROFIT = "order.profit.normal";
    /**
     * C端1.3后启用
     */
    public static final String EXCHANGE_SWD_LJDW_TO_CLIENT_ORDER_PROFIT = "swd_ljdw_to_client_order_profit";
    public static final String QUEUE_ORDER_EXPIRE_DELAY = "order_expire_delay";
    public static final String ROUTING_KEY_ORDER_EXPIRE_DELAY = "order.expire.relay";

    /** 设备激活队列-C端服务延长 */
    public static final String EXCHANGE_CLIENT_SERVICE_EXTENSION = "client_service_extension";
    public static final String QUEUE_SERVICE_EXTENSION = "service_extension";
    public static final String ROUTING_KEY_SERVICE_EXTENSION = "service_extension";

    /** B端扣除录音余额队列 */
    public static final String QUEUE_VOICE_TOTAL_TIME = "voice_total_time";
    /** C端扣除录音余额队列 */
    public static final String QUEUE_CLIENT_VOICE_TOTAL_TIME = "client_voice_total_time";

    /** 定位数据 */
    public static final String GATEWAY_POSITION_QUEUE = "gatewayPositionQueue";
    public static final String GATEWAY_POSITION_QUEUE_NAME = "gateway_position";
    public static final String CHANGE_GATEWAY_POSITION = "ex_gateway_position";
    /** 手机定位队列*/
    public static final String PHONE_POSITION_ROUTE_KEY = "phone_position";
    public static final String PHONE_POSITION_EXCHANGE_NAME = "phone_position_exchange";
    public static final String PHONE_POSITION_QUEUE_NAME = "phone_position_queue";

    /** C端业务通知 */
    public static final String EXCHANGE_BUSINESS_TO_CLIENT = "exchange_business_to_client";
    public static final String ROUTING_KEY_SERVICE_PROVIDER = "client.service.provider";
    public static final String QUEUE_SERVICE_PROVIDER = "service_provider_queue";

    /** C端-录音日志 */
    public static final String EXCHANGE_CLIENT_VOICE_LOG = "client_voice_log";
    public static final String QUEUE_VOICE_LOG = "voice_log";
    public static final String ROUTING_KEY_VOICE_LOG = "voice_log";

    /** C端国际版-订阅国际卡C套餐 */
    public static final String EXCHANGE_CLIENT_SUBSCRIBE_SIM_CARD = "client_subscribe_sim_card";
    public static final String QUEUE_SUBSCRIBE_SIM_CARD = "subscribe_sim_card";
    public static final String ROUTING_KEY_SUBSCRIBE_SIM_CARD = "subscribe_sim_card";

    /** 录音下载任务路由键 */
    public static final String ROUTING_KEY_VOICE_DOWNLOAD_TASK = "voice_download_task";

    /** 报表导出任务 */
    public static final String EXCHANGE_EXPORT_TASK = "export_task_exchange";
    public static final String QUEUE_EXPORT_TASK_MANUAL = "export_task_manual";
    public static final String ROUTING_KEY_EXPORT_TASK_MANUAL = "export_task_manual";
    public static final String QUEUE_EXPORT_TASK_DAILY = "export_task_daily";
    public static final String ROUTING_KEY_EXPORT_TASK_DAILY = "export_task_daily";
    public static final String QUEUE_EXPORT_TASK_WEEKLY = "export_task_weekly";
    public static final String ROUTING_KEY_EXPORT_TASK_WEEKLY = "export_task_weekly";
    public static final String QUEUE_EXPORT_TASK_MONTHLY = "export_task_monthly";
    public static final String ROUTING_KEY_EXPORT_TASK_MONTHLY = "export_task_monthly";

    /** 设备激活、上线 */
    public static final String SWD_LJDW_TER_EXCHANGE = "swd_ljdw_ter";
    public static final String TER_MSG_QUEUE = "ter_msg";
    public static final String TER_MSG_ROUTING_KEY = "ter_msg";
    /** 旧网关-设备激活、上线 */
    public static final String TER_ACTIVE_MSG_QUEUE = "ter_active_msg";
    /** 延迟指令补发 */
    public static final String DELAY_LETTER_EXCHANGE = "delay_letter_exchange";
    public static final String DELAY_LETTER_COMMAND_QUEUE = "delay_letter_command_queue";
    public static final String DELAY_LETTER_COMMAND_ROUTING_KEY = "delay_letter_command_queue";
    /** 延迟队列 */
    public static final String DELAY_LETTER_PRODUCT_EXCHANGE = "delay_letter_product_exchange";
    public static final String DELAY_3SECONDS_QUEUE = "delay_3s_queue";
    public static final String DELAY_3SECONDS_ROUTING_KEY = "delay_3s_queue";
    /** 设备操作 */
    public static final String DOWN_ORDER_EXCHANGE = "downOrderExchange";
    public static final String DOWN_ORDER_EXCHANGE_NAME = "down_order";
    public static final String WEB_CAR_CONSUMER_QUEUE = "webCarConsumerQueue";
    public static final String WEB_CAR_CONSUMER_QUEUE_NAME = "web_car_consumer";
    public static final String BROADCAST_PATTERN = "broadcast";
    /** 设备状态 */
    public static final String GATEWAY_STATUS_EXCHANGE = "gatewayStatusExchange";
    public static final String GATEWAY_STATUS_EXCHANGE_NAME = "ex_gateway_status";
    public static final String GATEWAY_STATUS_QUEUE = "gatewayStatusQueue";
    public static final String GATEWAY_STATUS_QUEUE_NAME = "gateway_status";
    public static final String GATEWAY_STATUS_ROUTING_KEY = "gateway_status";
    /** 设备报警 */
    public static final String TER_ALARM_EXCHANGE = "ter_alarm";
    public static final String SWD_LJDW_ALARM_QUEUE = "swd_ljdw_alarm";
    public static final String SWD_LJDW_ALARM_ROUTING_KEY = "swd_ljdw_alarm";
    /** 设备报警事件 */
    public static final String EVENT_BUS_EXCHANGE = "eventBusExchange";
    public static final String EVENT_BUS_EXCHANGE_NAME = "event_bus";

    /** 服务拆分-通用中心-日志 */
    public static final String SYS_LOG_KEY = "sys_log";
    public static final String LOGIN_LOG_KEY = "login_log";
    public static final String GEO_KEY_REQ_LOG_KEY = "geo_key_req_log";
    public static final String GEO_KEY_CLIENT_LOG_KEY = "geo_key_client_log";
    public static final String SYS_LOG_QUEUE = "sys_log_queue";
    public static final String LOGIN_LOG_QUEUE = "login_log_queue";
    public static final String GEO_KEY_REQ_LOG_QUEUE = "geo_key_req_log_queue";
    public static final String GEO_KEY_CLIENT_LOG_QUEUE = "geo_key_client_log_queue";
    public static final String LOG_EXCHANGE = "log_exchange";
    /**网关设备扫描枪*/
    public static final String GATEWAY_SCANNER_QUEUE = "gatewayScannerQueue";
    public static final String GATEWAY_SCANNER_QUEUE_NAME = "gateway_scanner";

    /**里程归档数据*/
    public static final String POSITION_ARCHIVE_OVERVIEW_EXCHANGE = "swd_ljdw_poisition_archive_overview";
    public static final String POSITION_ARCHIVE_OVERVIEW_QUEUE = "poisition_archive_overview";
    public static final String POSITION_ARCHIVE_OVERVIEW_ROUTING_KEY = "poisition_archive_overview";
    /**定制客户-金域医疗-定位推送*/
    public static final String KINGMED_ASSETS_LOCATION = "kingmed_assets_location";
    /**定制客户-绿色惠联-定位推送*/
    public static final String HELLOGIL_LOCATION = "hellogil_location";
    /**定位数据双写*/
    public static final String POSITION_DOUBLE_WRITE = "position_double_write";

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

    public static final String GATEWAY_RFID_PUNCH_PATTERN = "rfid_punch";
    
    /**
     * 视频上传任务
     */
    public static final Integer VIDEO_UPLOAD = 1214;
    
    /**
     * 取消上传任务
     */
    public static final Integer VIDEO_CANCEL_UPLOAD = 1215;

    /** -------------------------------------------------推送台湾Mq_MsgId-----------------------------------------------*/

    /** 设备点火*/
    public static final int MSG_ID_ACC_ON = 1000;
    /** 设备熄火*/
    public static final int MSG_ID_ACC_OFF = 1001;
    /** 设备发动期间的定位信息*/
    public static final int MSG_ID_POSITION = 1002;

    /**
     * 子标签路由
     */
    public static final String GATEWAY_LABEL_PATTERN = "gateway_label";
    
    /* ------------------------------------------------推送回调Mq--------------------------------------------------------*/
    /**
     * 华为推送回调MQ处理routingKey
     */
    public static final String TOPIC_APP_PUSH_HUAWEI_ROUTING_KEY = "topic_app_push_huawei";
    public static final String GROUP_APP_PUSH_HUAWEI_ROUTING_KEY = "group_app_push_huawei";
    
    /**
     * 小米推送回调MQ处理routingKey
     */
    public static final String TOPIC_APP_PUSH_XIAOMI_ROUTING_KEY = "topic_app_push_xiaomi";
    public static final String GROUP_APP_PUSH_XIAOMI_ROUTING_KEY = "group_app_push_xiaomi";
    
    /**
     * 荣耀推送回调MQ处理routingKey
     */
    public static final String TOPIC_APP_PUSH_HONOR_ROUTING_KEY = "topic_app_push_honor";
    public static final String GROUP_APP_PUSH_HONOR_ROUTING_KEY = "group_app_push_honor";
    
    /**
     * OPPO推送回调MQ处理routingKey
     */
    public static final String TOPIC_APP_PUSH_OPPO_ROUTING_KEY = "topic_app_push_oppo";
    public static final String GROUP_APP_PUSH_OPPO_ROUTING_KEY = "group_app_push_oppo";
    
    /**
     * VIVO推送回调MQ处理routingKey
     */
    public static final String TOPIC_APP_PUSH_VIVO_ROUTING_KEY = "topic_app_push_vivo";
    public static final String GROUP_APP_PUSH_VIVO_ROUTING_KEY = "group_app_push_vivo";



}
