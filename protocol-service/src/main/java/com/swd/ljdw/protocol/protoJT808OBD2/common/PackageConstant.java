package com.swd.ljdw.protocol.protoJT808OBD2.common;

import com.swd.ljdw.protocol.pojo.Multimedia;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

/**
 * @author LSY
 * @since 2022/8/16
 */
public class PackageConstant {
    /**
     * 标识符
     **/
    public static final byte SYMBOL = 0x7e;
    public static final ByteBuf SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(new byte[]{SYMBOL});
    public static final ByteBuf START_SYMBOL_BYTE_BUF = SYMBOL_BYTE_BUF;
    public static final ByteBuf END_SYMBOL_BYTE_BUF = SYMBOL_BYTE_BUF;


    /**
     * 终端通用应答
     **/
    public static final Integer DEVICE_REPLY_COMM = 0x0001;
    /**
     * 平台通用应答
     **/
    public static final Integer PLATFORM_REPLY_COMM = 0x8001;
    public static final int PLATFORM_REPLY_COMM_BODY_LENGTH = 18;
    public static final byte PLATFORM_REPLY_COMM_SUCCESS = 0;
    public static final byte PLATFORM_REPLY_COMM_FAIL = 1;
    public static final byte PLATFORM_REPLY_COMM_ERROR = 2;
    public static final byte PLATFORM_REPLY_COMM_UNSUPPORTED = 3;

    /**
     * 终端心跳
     **/
    public static final Integer HEART_BEAT_COMM = 0x0002;
    /**
     * 终端心跳 安易行 补标心跳
     **/
    public static final Integer HEART_BEAT_COMM_SPECIAL = 0xFFFF;
    /**
     * 终端注册
     **/
    public static final Integer REGISTER_COMM = 0x0100;
    public static final Integer REGISTER_COMM_REPLY = 0x8100;
    /**
     * 终端注销
     **/
    public static final Integer LOG_OUT_COMM = 0x0003;
    /**
     * 终端鉴权
     **/
    public static final Integer AUTH_COMM = 0x0102;
    /**
     * 位置信息汇报
     **/
    public static final Integer LOCATION_COMM = 0x0200;
    /** 位置信息查询应答 **/
    public static final Integer GET_LOCATION_REPLY_COMM = 0x0201;
    /**
     * 位置信息批量汇报
     **/
    public static final Integer MULTI_LOCATION_COMM = 0x0704;
    /**
     * 数据上行透传
     **/
    public static final Integer UPLOAD_COMM = 0x0900;
    /**
     * 主动上报版本信息
     **/
    public static final Integer VER_REPORT_COMM = 0x0205;
    /**
     * 主动上报版本信息响应
     **/
    public static final Integer VER_REPORT_REPLY_COMM = 0x8205;
    /**
     * 设置终端参数
     **/
    public static final Integer SET_CONFIG_COMM = 0x8103;
    /**
     * 查询终端参数
     **/
    public static final Integer GET_CONFIG_COMM = 0x8104;
    /**
     * 位置信息查询
     **/
    public static final Integer GET_LOCATION_COMM = 0x8201;
    /**
     * 文本信息下发 0x8300
     **/
    public static final Integer TEXT_MSG_DELIVERY_COMM = 0x8300;
    /**
     * 下行透传 0x8900
     **/
    public static final Integer TEXT_MSG_DELIVERY_COMM_PRO = 0x8900;
    /**
     * 下行透传 0x8900
     */
    public static final int CMD_COMMAND_EX = 0x8900;
    /**
     * 文本信息回复
     **/
    public static final Integer TEXT_MSG_REPLY_COMM = 0x6006;
    /**
     * 终端控制
     **/
    public static final Integer CONTROL_COMM = 0x8105;
    /**
     * 终端升级结果通知
     **/
    public static final Integer UPGRADE_RES_REPORT_COMM = 0x0108;
    /**
     * 驾驶员身份信息采集
     **/
    public static final Integer DRIVER_ID_COLLECTION_COMM = 0x0702;
    /**
     * 临时位置跟踪控制
     **/
    public static final Integer TEMP_LOCATION_TRACE_CONTROL_COMM = 0x8202;
    /**
     * V5抓拍
     **/
    public static final Integer TEXT_MSG_CAPTURE_COMM = 0xA801;
    /**
     * 抓拍（808标准）
     */
    public static final Integer TEXT_MSG_CAPTURE_COMM_808 = 0x8801;
    /**
     * 抓拍应答
     **/
    public static final Integer CAPTURE_RESPONSE = 0x0A05;
    /**
     * 抓拍应答（808标准）
     */
    public static final Integer CAPTURE_RESPONSE_808 = 0x0805;
    /**
     * 多媒体事件信息上传
     **/
    public static final Integer UPLOAD_MULTIMEDIA_EVENT_INFORMATION = 0x0A01;
    /**
     * 多媒体事件信息上传（808标准）
     */
    public static final Integer UPLOAD_MULTIMEDIA_EVENT_INFORMATION_808 = 0x0801;

    public static final Integer UPLOAD_MULTIMEDIA_EVENT_INFORMATION_808_0800 = 0x0800;
    /**
     * 终端上传音视频资源列表
     **/
    public static final Integer VIDEO_LIST = 0x1A05;

    /**
     * 终端上传音视频资源列表-V6/V6S/V7/V7PRO/V8/V8PRO
     */
    public static final Integer VIDEO_LIST_V6 = 0x1205;

    /**
     * 录像文件搜索请求
     * 2025-09-16和硬件确认V5也改用0x9205，故弃用0x9A05
     **/
    @Deprecated
    public static final Integer VIDEO_LIST_REQUEST = 0x9A05;

    /**
     * 录像文件搜索请求-V5/V6/V6S/V7/V7PRO/V8/V8PRO
     */
    public static final Integer VIDEO_LIST_REQUEST_V6 = 0x9205;

    /**
     * 录像回放请求
     **/
    public static final Integer VIDEO_PLAYBACK_REQUEST = 0x9201;
    /**
     * 实时音视频传输请求
     */
    public static final Integer REAL_VIDEO = 0x9101;

    /**
     * 实时音视频传输控制
     */
    public static final Integer REAL_VIDEO_CONTROLLER = 0x9102;

    /**
     * 录像回放控制
     */
    public static final Integer VIDEO_PLAYBACK_REQUEST_CONTROLLER = 0x9202;

    /**
     * 视频文件上传指令
     */
    public static final Integer FILE_REQUEST_COMM = 0x9206;
    /**
     * 视频文件上传完成通知指令
     */
    public static final Integer FILE_UPLOAD_FINISHED_COMM = 0x1206;
    /**
     * 文件上传控制指令
     */
    public static final Integer FILE_UPLOAD_CONTROLLER_COMM = 0x9207;
    /** 附件上传指令 */
    public static final Integer ATTACH_REQUEST_COMM = 0x9208;
    /** 报警附件信息上报 */
    public static final Integer ATTACH_INFO_UPLOAD_COMM = 0x1210;
    /** 文件信息上报 */
    public static final Integer ATTACH_FILE_INFO_UPLOAD_COMM = 0x1211;
    /** 文件上传完成 */
    public static final Integer ATTACH_FILE_UPLOAD_FINISHED_COMM = 0x1212;
    /** 文件上传完成应答 */
    public static final Integer ATTACH_FILE_UPLOAD_FINISHED_REPLY_COMM = 0x9212;
    /** 博实结私有协议：v5设备查询软件版本/查询参数配置消息体ID */
    public static final Integer BSJ_PRIVATE_PROTOCOL_6006 = 0x6006;
    /** 多媒体数据上传 */
    public static final Integer MULTIMEDIA_UPLOAD_COMM = 0x0801;
    /** 多媒体数据上传结果 */
    public static final Integer MULTIMEDIA_UPLOAD_RESPONSE_COMM = 0x8800;
    /**
     * 人工确认报警消息id
     */
    public static final Integer ENSURE_SOS_MESSAGE_COMM = 0x8203;

    /**
     * 手动录音指令消息ID
     */
    public static final int CMD_VOICE = 0x8116;

    /**
     * 手动录音应答消息ID
     */
    public static final int CMD_VOICE_RESP =0x0116;
    /**
     * 终端属性报文上行
     */
    public static final int TERMINAL_ATTRIBUTE_MESSAGE = 0x0107;

    /**
     * 手动录音数据
     */
    public static final int CMD_VOICE_DATA = 0x0118;

    /**
     * 手动录音数据应答
     */
    public static final int CMD_VOICE_RESP_DATA = 0x8118;

    /**
     * 声控录音数据应答
     */
    public static final int VOICE_ACTIVATED_RECORDING_RESP = 0x8122;

    /**
     * 声控录音编号
     */
    public static final int VOICE_ACTIVATED_RECORDING_NUMBER = 0x0120;

    /**
     * 声控录音数据（上行）
     */
    public static final int VOICE_ACTIVATED_RECORDING_DATA = 0x0122;

    /**
     * Y402休眠电池电量更新
     */
    public static final int RESTING_CHARGE_UPDATE = 0x0210;

    /**
     * 假关机心跳
     */
    public static final int FALSE_SHUTDOWN_MSG_ID_TERMINAL_HEART_BEAT = 0x0F02;

    /**
     * 短信应答透传协议
     */
    public static final int SMS_REPLY_COMM = 0x1300;

    /**
     * 0x0900 V8 RFID打卡信息子信令
     */
    public static final int RFID_PUNCH_SUB_SIGNALING = 0x75;
    /**
     * 开始标识符下标
     **/
    public static final int START_SYMBOL_INDEX = 0;
    /**
     * 开始标识符长度
     **/
    public static final int START_SYMBOL_LENGTH = 1;
    /**
     * 命令字下标
     **/
    public static final int MSG_ID_INDEX = START_SYMBOL_INDEX + START_SYMBOL_LENGTH;
    /**
     * 命令字长度
     **/
    public static final int MSG_ID_LENGTH = 2;
    /**
     * 消息体属性下标
     **/
    public static final int MSG_PROPERTIES_INDEX = MSG_ID_INDEX + MSG_ID_LENGTH;
    /**
     * 消息体属性长度
     **/
    public static final int MSG_PROPERTIES_LENGTH = 2;
    public static final int MSG_LENGTH_INDEX = 0;
    public static final int MSG_LENGTH_LENGTH = 10;
    public static final int ENCRYPTION_INDEX = MSG_LENGTH_INDEX + MSG_LENGTH_LENGTH;
    public static final int ENCRYPTION_LENGTH = 3;
    public static final int SUBCONTRACT_FLAG_INDEX = ENCRYPTION_INDEX + ENCRYPTION_LENGTH;
    public static final int SUBCONTRACT_FLAG_LENGTH = 1;
    public static final int SUBCONTRACTED = 1;
    /**
     * 终端手机号下标
     **/
    public static final int PHONE_NUM_INDEX = MSG_PROPERTIES_INDEX + MSG_PROPERTIES_LENGTH;
    /**
     * 终端手机号长度
     **/
    public static final int PHONE_NUM_LENGTH = 6;
    /**
     * 消息流水号下标
     **/
    public static final int MSG_FLOW_ID_INDEX = PHONE_NUM_INDEX + PHONE_NUM_LENGTH;
    /**
     * 消息流水号长度
     **/
    public static final int MSG_FLOW_ID_LENGTH = 2;
    /**
     * 消息包封装项下标
     **/
    public static final int MSG_PACKET_ENCAPSULATION_INDEX = MSG_FLOW_ID_INDEX + MSG_FLOW_ID_LENGTH;
    /**
     * 消息包封装项长度
     **/
    public static final int MSG_PACKET_ENCAPSULATION_LENGTH = 4;

    /**
     * 消息总包数长度
     **/
    public static final int MSG_CHUNK_COUNT_LENGTH = 2;
    /**
     * 消息包序号长度
     **/
    public static final int MSG_CHUNK_ID_LENGTH = 2;
    /**
     * 结束标识符长度
     **/
    public static final int END_SYMBOL_LENGTH = 1;
    /**
     * 暂停ftp上传
     */
    public static final int FTP_UPLOAD_PAUSE = 0;
    /**
     * 继续ftp上传
     */
    public static final int FTP_UPLOAD_GOON = 1;
    /**
     * 取消ftp上传
     */
    public static final int FTP_UPLOAD_CANCEL = 2;

    public static final AttributeKey<ByteBuf> PHONE_NUM_ATTR_KEY = AttributeKey.valueOf("PHONE_NUM");
    public static final AttributeKey<ByteBuf> MSG_FLOW_ID_ATTR_KEY = AttributeKey.valueOf("MSG_FLOW_ID");
    public static final AttributeKey<ByteBuf> MSG_PROPERTIES_ATTR_KEY = AttributeKey.valueOf("MSG_PROPERTIES");
    public static final AttributeKey<ByteBuf> MSG_ID_ATTR_KEY = AttributeKey.valueOf("MSG_ID");
    public static final AttributeKey<String> SERIAL_NO_ATTR_KEY = AttributeKey.valueOf("SERIAL_NO");
    public static final AttributeKey<Multimedia> MULTIMEDIA_ATTR_KEY = AttributeKey.valueOf("MULTIMEDIA");
    public static final AttributeKey<Boolean> IS_SUPPLEMENT_ATTR_KEY = AttributeKey.valueOf("IS_SUPPLEMENT");

    /**
     * 抓拍控制指令
     **/
    public static final String INSTRUCTIONS_CAPTURE_CONTROL = "CAPTURE#";
    /**
     *抓拍控制指令 格式：CAPTURE#808:通道号（808标准）
     */
    public static final String INSTRUCTIONS_CAPTURE_CONTROL_V6 = "CAPTURE#808:";
    /**
     * 上传间隔指令(格式：<SPBSJ*P:BSJGPS*C:X> 例如：<SPBSJ*P:BSJGPS*C:3>)
     **/
    public static final String INSTRUCTIONS_UPLOAD_INTERVAL_CONTROL = "<SPBSJ*P:BSJGPS*C:";
    /**
     * 查询参数指令
     **/
    public static final String INSTRUCTIONS_QUERY_PARAM = "<CKBSJ>";
    /**
     * 查询版本指令
     **/
    public static final String INSTRUCTIONS_QUERY_VERSION = "<CKVER>";
    /**
     * 查询视频列表指令
     **/
    public static final String INSTRUCTIONS_QUERY_VIDEO_LIST = "VIDEO*LIST#";
    /**
     * 下发远程录像回放请求
     **/
    public static final String INSTRUCTIONS_VIDEO_PLAYbACK_LIST = "VIDEO*PLAYBACK*REQUEST#";

    /**
     * 远程录像回放控制--适用自研流媒体服务器
     */
    public static final String INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER = "VIDEO*PLAYBACK*REQUEST*CONTROLLER#";

    /**
     * 暂停/恢复视频流
     */
    public static final String INSTRUCTIONS_VIDEO_PLAYBACK_PAUSE = "VIDEO*PLAYBACK*PAUSE#";

    /**
     * RTVS通用控制指令请求---适用RTVS流媒体服务器
     */
    public static final String VIDEO_RTVS_REQUEST = "VIDEO*RTVS*REQUEST#";

    /**
     * 实时音视频传输指令-适用自研流媒体服务器
     */
    public static final String VIDEO_REAL_REQUEST = "VIDEO*REAL*REQUEST#";

    /**
     * 实时音视频传输控制-适用自研流媒体服务器
     */
    public static final String VIDEO_REAL_CONTROLLER = "VIDEO*REAL*CONTROLLER#";

    /** 附件上传指令（用于网关标识）  格式：ATTACH*报警标识号*附件批次号 */
    public static final String ATTACH_REQUEST_PREFIX = "ATTACH";

    /**
     * 文件上传FTP指令 格式：FTP*报警标识号
     */
    public static final String FTP_UPLOAD_REQUEST = "FTP*UPLOAD*REQUEST#";
    /**
     * 文件取消FTP指令 格式：FTP*CANCEL*REQUEST#
     */
    public static final String FTP_CANCEL_REQUEST = "FTP*CANCEL*REQUEST#";
    public static final String ATTACH_REQUEST_DELIMITER = "*";

    /** 自动录音 */
    public static final String AUTO_RECORD_PREFIX = "ZDLY";
    /** 声控录音 */
    public static final String VOICE_CONTROL_RECORD_PREFIX = "CXLY";
    public static final String RECORD_DELIMITER = ",";
    public static final String RECORD_END = "#";

    /** 补传，网关自用 */
    public static final String MULTIMEDIA_UPLOAD_RESPONSE = "MULTIMEDIA_UPLOAD_RESPONSE";
    /** 命令分隔符 */
    public static final String CONTROL_DELIMITER = ",";
    /**
     * 参数内容分隔符
     */
    public static final String CONTROL_COLON = ":";
    /**
     * 命令结束符
     */
    public static final String CONTROL_END = "#";

    /** 位置信息查询指令 */
    public static final String GET_LOCATION_REQUEST ="LJDW#";

    public static final String ENSURE_SOS_MESSAGE = "ENSURE*SOS*MESSAGE#";

    /** 查询震动报警状态 */
    public static final String QUERY_VIBRATION_ALARM_STATUS ="SENALM?";

    /** 查询终端参数 */
    public static final String QUERY_TERMINAL_PARAMETERS ="SR";

    /** 设防 */
    public static final String FORTIFY = "111";
    /**
     * G612A设防撤防前缀
     */
    public static final String FORTIFY_RBY_PREFIX = "DEFMODE";

    /**
     * G511/G611设防/G612A撤防
     */
    public static final String FORTIFY_RBY = "DEFMODE,0#";

    /** 撤防 */
    public static final String WITHDRAW_A_GARRISON = "000";
    /**
     * G611/G511撤防
     */
    public static final String WITHDRAW_A_GARRISON_RBY = "DEFMODE,2#";

    /**
     * G612A设防
     */
    public static final String G612A_FORTIFY_RBY = "DEFMODE,1#";

    /**
     * C8设防
     */
    public static final String C8_FORTIFY_RBY = "SENALM,ON,1#";
    /**
     * C7/C8设防
     */
    public static final String C8_WITHDRAW_A_GARRISON_RBY = "SENALM,OFF,1#";
    /**
     * TTS文字播报
     */
    public static final String TXT_AUDIO_MSG = "txtAudioMsg";

    /**
     * G431,G612,G481X,G481Z,G481D声控录音开启
     */
    public static final String G431_VCR_ON = "DB,1";

    /**
     * G431,G612,G481X,G481Z,G481D声控录音关闭
     */
    public static final String G431_VCR_OFF = "DB,0";

    /**
     * G431,G612,G481X,G481Z,G481D手动录音
     */
    public static final String G431_MANUAL_RECORDING = "SOUND,";
    /**
     * G612A声控录音开启
     */
    public static final String VCR_ON = "SODALM,";
    /**
     * G612A/G430/G440/G511/G611声控录音开启
     */
    public static final String G430_VCR_ON = "SODALM,ON,";
    /**
     * G612A/G430/G440/G511/G611声控录音关闭
     */
    public static final String G430_VCR_OFF = "SODALM,OFF#";
    /**
     * G612A/G430/G440/G511/G611持续录音开启
     */
    public static final String G430_CONTINUOUS_RECORDING_ON = "CXLY,ON,";
    /**
     * G612A/G430/G440/G511/G611持续录音关闭
     */
    public static final String G430_CONTINUOUS_RECORDING_OFF = "CXLY,OFF#";
    /**
     *  G612A/G430/G440/G511/G611手动录音
     */
    public static final String G430_MANUAL_RECORDING = "LY,";

    public static final String COMM_DELIMITER = ",";

    public static final String FORMAT_THE_MEMORY_CARD ="<SPBSJ*P:BSJVIDEO*FMTDISK:1>";

    //V5开启语音播报
    public static final String V5_OPEN_WEL_AUDIO ="<EXT00HEXT31/customer/bsjcr welAudio";

    //V5开启语音播报
    public static final String V5_CLOSE_WEL_AUDIO ="<EXT00HEXT35/customer/bsjcr welAudio";

    //V5监听关闭/开启
    public static final String V5_CLOSE_AND_OPEN_AUDIO ="<EXT00HEXT42/customer/bsjcr encodeType set audio";


    /**
     *  G612A,G431,G612,G481X,G481Z,G481D立即定位
     */
    public static final String LOCATION_IMMEDIATE = "C";

    /**
     *  G612A查询参数指令
     */
    public static final String PARAMS = "PARAM#";
    /**
     *  G612A查询参数指令
     */
    public static final String STATUS ="STATUS#";

    /**
     *  G612A查询参数指令
     */
    public static final String CXLY ="CXLY#";

    /**
     *  G612A查询参数指令
     */
    public static final String SODALM = "SODALM#";

    /**
     *  G612A查询参数指令
     */
    public static final String SOS = "SOS#";

    /**
     *  S17L/S17LA设防指令
     */
    public static final String S17L_FORTIFY = "ddc,2";

    /**
     *  S17L/S17LA撤防指令
     */
    public static final String S17L_FORTIFY_RBY = "ddc,0";


    // <EXT00HEXT24/dvr/bin/bsjctl format a> V6/V7PRO/V8/V8PRO 格式化卡1
    // <EXT00HEXT24/dvr/bin/bsjctl format b> V6/V7PRO/V8/V8PRO 格式化卡2
    public static final String FORMATTED_CARD ="<EXT00HEXT24/dvr/bin/bsjctl";

    /**
     * 持续录音开启
     */
    public static final String G612A_CONTINUOUS_RECORDING_ON = "CXLY,ON#";
    /**
     * G612A定位模式指令前缀
     */
    public static final String G612A_POSITIONING_MODE = "FREQ";

    /**
     * G612ALbs开启关闭指令前缀
     */
    public static final String LBS_PREFIX = "LBSON";

    /**
     * G612ASos指令前缀
     */
    public static final String SOS_PREFIX = "SOS";

    /**
     * G612A恢复出厂设置指令
     */
    public static final String FACTORY = "FACTORY#";

    /**
     * G612A设备重启指令
     */
    public static final String RESET = "RESET#";

    public static final String MODE_PREFIX = "MODE";

    public static final String ACOUSTIC_SENSITIVITY_PREFIX ="MICTHRESHOLD";

    public static final String SHAKE_SENSITIVITY_PREFIX ="VIB";

    public static final String SHAKE_ALARM_PREFIX ="SENALM";

    public static final String LOW_BATTERY_ALARM_PREFIX ="BATALM";

    public static final String LIGHT_SENSATION_ALARM_PREFIX ="REMALM";

    public static final String FALSE_SHUTDOWN_PREFIX ="OFFLINE";


    /**
     * G430语音播报指令
     */
    public static final String VOICE_BROADCAST = "VoiceMsg,1";

    /**
     * V7设置终端心跳发送间隔指令，单位为s
     */
    public static final String V7_HEART_BEAT_INTERNAL = "808set81031";


    /**
     * 低电报警指令前缀（CZ01, CZ02, iZ01, iZ02）
     */
    public static final String LOW_BATTERY_ALARM_CONFIG_PREFIX = "DDBJ";

    /**
     * 震动报警指令前缀（CZ01, CZ02, iZ01, iZ02）
     */
    public static final String VIBRATION_ALARM_CONFIG_PREFIX = "ZDBJ";

    /**
     * 寻找设备指令（iZ01）
     */
    public static final String FIND_DEVICE = "XZSB#";

    /**
     * 终端重启指令（新设备：CZ01, CZ02, iZ01, iZ02）
     */
    public static final Integer TERMINAL_RESET_COMM = 0x8155;

    /**
     * 设置电话本指令（新设备：iZ01）
     */
    public static final Integer SET_PHONE_BOOK_COMM = 0x8401;

    
    
    public enum ControlSubCommand {
        /** 终端控制-终端复位(重启) */
        CONTROL_COMM_RESET((short) 0x04),
        /** 终端控制-终端恢复出厂设置 */
        CONTROL_COMM_RESET_EXT((short) 0x05),
        /** 终端控制-开启连续录音 */
        CONTROL_COMM_AUTO_RECORD((short) 0x17),
        /** 终端控制-声控录音 */
        CONTROL_COMM_VOICE_CONTROL_RECORD((short) 0x18),
        /** 终端控制-断油电 */
        CONTROL_COMM_CUT_OFF((short) 0x64),
        /** 终端控制-恢复油电 */
        CONTROL_COMM_RESTORE((short) 0x65),
        /** 终端控制-外部设防 */
        CONTROL_COMM_DEFENCE((short) 0x66),
        /** 终端控制-外部撤防 */
        CONTROL_COMM_CANCEL_DEFENCE((short) 0x67);

        private final short id;

        ControlSubCommand(short id) {
            this.id = id;
        }

        public short getId() {
            return id;
        }
    }
}
