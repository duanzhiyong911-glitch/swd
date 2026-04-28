package com.swd.ljdw.general.service.mq.remote.honor.constant;

/**
 * 荣耀推送错误码
 */
public class HonorErrorCodeConstant {
    // 请求成功。
    public static final int SUCCESS = 200;

    // 参数错误。请检查响应内容错误码并根据错误码进一步排查问题。
    public static final int PARAM_ERROR = 400;

    // 鉴权不通过。请检查access Token是否正确。
    public static final int AUTHENTICATION_FAILED = 403;

    // 找不到服务。请检查请求URI是否正确。
    public static final int SERVICE_NOT_FOUND = 404;

    // 服务内部错误。请自行检查请求方式及请求报文格式是否与文档一致，检查后仍未解决，
    // 请反馈详细报文到honorpush@honor.com
    public static final int INTERNAL_SERVER_ERROR = 500;

    // 请求连接异常，常见于网络状况不稳定。建议稍后重试。
    public static final int CONNECTION_ERROR = 502;

    // 超出最大QPS限制（单应用统一3000），请稍后再试。
    public static final int QPS_LIMIT_EXCEEDED = 503;

    // 部分Token发送成功，返回的failTokens为发送失败的Token。请检查返回值中发送失败的Token。
    public static final int PARTIAL_TOKEN_SUCCESS = 80100000;

    // 消息结构体错误。按照响应消息中的提示，请检查消息结构体的参数。
    public static final int MESSAGE_STRUCTURE_ERROR = 80100003;

    // push token is repeat。请检查是否有重复的pushToken。
    public static final int PUSH_TOKEN_REPEAT = 80300006;

    // 所有Token都是无效的。同一个设备，不同应用的Token原则上是不一样，但实际操作时可能误传递同样的值。
    // 客户端应用配置的应用包名、应用ID与申请的不一致。检查获取access_token的URL是否正确。检查消息发送的URL是否正确。
    public static final int ALL_TOKENS_INVALID = 80300007;

    // 消息体大小超过系统设置的默认值（4096Bytes）。请求消息体大小超过默认值，请减小消息体后重新发送消息。
    public static final int MESSAGE_SIZE_EXCEEDED = 80300008;

    // 每次推送push token数量不能超过1000。请检查pushtoken数量是否超过1000。
    public static final int PUSH_TOKEN_LIMIT_EXCEEDED = 80300010;

    // receipt id is not match。receiptId不匹配。
    public static final int RECEIPT_ID_MISMATCH = 80200020;

    // timestamp is null。请检查timestamp。
    public static final int TIMESTAMP_NULL = 10001;

    // timestamp不合法。请获取当前有效的timestamp及检查timestamp是否合法。
    public static final int INVALID_TIMESTAMP = 10207;

    // push token is null。请填写pushToken。
    public static final int PUSH_TOKEN_NULL = 10300;

    // appId is not found。appId不存在。
    public static final int APP_ID_NOT_FOUND = 10205;
}
