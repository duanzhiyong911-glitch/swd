package com.swd.ljdw.multimedia.constant;

import java.util.HashSet;
import java.util.Set;

/**
 * 录音 常量
 *
 * @author: saiuna
 * @Date: 2020/11/18  18:32
 */
public class VoiceConstant {

    public static final int[] AMR_FRAME_LEN = {12, 13, 15, 17, 19, 20, 26, 31, 5, 6, 5, 5, 0, 0, 0, 0};

    // ogg格式
    public final static byte[] OGG_HEADER = new byte[]{0x4F, 0x67, 0x67, 0x53};

    public final static String OGG_SUFFIX = "ogg";

    /**
     * 可以录音
     */
    public static final Integer YES_VOCIE = 0;
    /**
     * 不能录音
     */
    public static final Integer NO_VOCIE = 1;

    /**
     * 自动录音中
     */
    public static final Integer EXECUTE_VOCIE = 2;


    /**
     * 设备离线
     */
    public static final String MSG_CAR_OFFLINE = "offline";
    /**
     * 录音执行中
     */
    public static final String MSG_VOCIE_EXECUTE = "execute";

    public final static String WAV_SUFFIX = "wav";

    public final static String FLAC_SUFFIX = "flac";

    /**
     * 失败
     */
    public static final Integer STATU_FAIL = 0;

    /**
     * 成功
     */
    public static final Integer STATU_SUCCESS = 1;

    /**
     * 发起者为系统
     */
    public static final Integer SENDER_SYSTEM = 1;
    /**
     * 发起者为用户
     */
    public static final Integer SENDER_USER = 2;

    /**
     * 执行回复
     */
    public static final Integer MSG_TYPE_EXECUTE = 2;

    /**
     * 执行结果
     */
    public static final Integer MSG_TYPE_RESULT = 3;

    /**
     * 普通录音
     */
    public static final Integer GENERAL_QUALITY_VOICE= 0;

    /**
     * 高清录音
     */
    public static final Integer HD_QUALITY_VOICE = 1;
    /**
     * 自动合并录音时长
     */
    public static final int AUTO_MERGE_VOICE_TIME = 5;

    /**
     * 录音包默认时长30s
     */
    public static final Long DEFAULT_VOICE_TIME = 30L;

    /**
     * 无限录音标识
     */
    public static final Integer UNLIMITED_VOICE_TIME = 1;

    /**
     * 无限录音时长
     */
    public static final Integer UNLIMITED_VOICE_TIME_LONG = -999;

    /**时间差*/
    public static final int EXPECT_TIME = 15;

    /**录音指令检查时间*/
    public static final long CHECK_TIME = 15;


    public static Set<String> vocieOrderMap = new HashSet<>();

    static {
        // 1 开启自动录音 0 :关闭自动录音
        vocieOrderMap.add("<SPBSJ*P:BSJGPS*6M:1>");
        vocieOrderMap.add("<SPBSJ*P:BSJGPS*6M:0>");
        vocieOrderMap.add("<SPBSJ*P:BSJGPS*7J:1>");
        vocieOrderMap.add("<SPBSJ*P:7J:0>");
    }

//    0：未发送 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答
    public enum StateEnum {
        /**
         * 未发送 0
         */
        UNSEND(0, "未发送"),
        /**
         * 已失效 1
         */
        EXPIRED(1, "已失效"),
        /**
         * 已下发 2
         */
        SEND_OUT(2, "已下发"),
        /**
         * 执行成功 3
         */
        SUCCESS(3, "执行成功"),
        /**
         * 执行失败 4
         */
        FAIL(4, "执行失败"),
        /**
         * 已发送无应答 5
         */
        SEND_NOT_RESPOND(5, "已发送无应答");


        private int code;
        private String msg;

        StateEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }


    // 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
    /**
     *  录音类型
     * @author: saiuna
     * @Date: 2020/11/25  14:43
     */
    public enum VoiceTypeEnum{
        /**
         * -1：默认值，表示不是录音
         */
        DEFAULT(-1, "默认值"),
        /**
         * 0: 手动录音
         */
        MANUAL_RECORD(0, "手动录音"),
        /**
         * 1: 开启自动录音
         */
        AUTO_RECORD(1, "开启自动录音"),

        /**
         *  2： 关闭自动录音
         */
        CLOSE_RECORD(2, "关闭自动录音");

        private int code;
        private String msg;

        VoiceTypeEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }


    public enum ExpireMsgTypeEnum {
//        消息类型 1: 指令内容, 2: 执行回复, 3: 执行结果, 4: 录音文件， 5：5分钟约束检测

//        信息状态 0 失败 1 成功
        /**
         * 指令内容 1
         */
        ORDERY_CONTENT(1, "指令内容"),
        /**
         * 执行回复 2
         */
        EXECUTE_ANSWER(2, "执行回复"),
        /**
         * 执行结果 3
         */
        EXECUT_RESULT(3, "执行结果"),
        /**
         * 录音文件 4
         */
        VOICE_FILE(4, "录音文件"),

        /**
         * 待5分钟后更新（定期更新类型） 5
         */
        WAIT_CHECK(5, "待5分钟后更新"),

        /**
         * 延迟处理
         */
        DELAY_NO_MORE(6, "延迟处理"),

        /**
         * 设备离线
         */
        OFFICE(7, "设备离线");
//        /**
//         * 待更新状态（定时任务更新， 更新后改为结果）
//         */
//        MSG_TYPE_WAIT_RESPOND(3, "待回应");

        private int code;
        private String msg;

        ExpireMsgTypeEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }


    /** 默认值 */
    public static final Integer VOICE_IDENTIFICATION_DEFAULT = 0;

    //AMR格式
    public final static byte[] AMR_HEADER = new byte[]{0x23, 0x21, 0x41, 0x4D, 0x52, 0x0A};

    public final static int ARM_MIN_LENGTH = 6;


    //WAV格式
    public final static byte[] WAV_HEADER = new byte[]{0x52, 0x49, 0x46, 0x46};

    public final static int WAV_MIN_LENGTH = 4;

}
