package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.util.EnumSingletonMapChecker;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 详尽错误类型(二级错误类型)<br/>
 * <br/>
 * 详尽错误编码(构造函数中的detailedErrorCode)要求：<br/>
 * <ul>
 *     <li>3个数字</li>
 *     <li>各详尽错误编码具有唯一性</li>
 * </ul>
 *
 * @author LSY
 * @since 2024/8/12
 */
@Getter
public enum DetailedErrorType implements ErrorType {
    // region SourceErrorType.CLIENT(客户端错误)
    // region AbbreviatedErrorType.REQUEST_ERROR(请求异常)
    /**
     * 重复请求<br/>
     * C01001
     */
    REPEAT_REQUEST(AbbreviatedErrorType.REQUEST_ERROR, "001","10028", "重复请求"),
    // endregion

    // region AbbreviatedErrorType.FUNCTION_PERMISSIONS_ERROR(功能权限异常)
    /**
     * 无功能权限<br/>
     * C03001
     */
    NO_FUNCTION_PERMISSION(AbbreviatedErrorType.FUNCTION_PERMISSIONS_ERROR, "001", "10029", "无功能权限"),
    // endregion

    // region AbbreviatedErrorType.DATA_PERMISSIONS_ERROR(数据权限异常)
    /**
     * 无权操作数据<br/>
     * C04001
     */
    NO_DATA_PERMISSION(AbbreviatedErrorType.DATA_PERMISSIONS_ERROR, "001","10030", "无权操作数据"),
    // endregion

    // region AbbreviatedErrorType.PARAM_ERROR(参数异常)
    /**
     * 参数不能为空<br/>
     * C05001
     */
    PARAM_IS_NULL(AbbreviatedErrorType.PARAM_ERROR, "001", "10031", "参数不能为空"),
    /**
     * 参数取值错误<br/>
     * C05002
     */
    PARAM_VALUE_ERROR(AbbreviatedErrorType.PARAM_ERROR, "002", "10032", "参数取值错误"),
    /**
     * 参数冲突<br/>
     * C05003
     */
    PARAM_VALUE_CONFLICT(AbbreviatedErrorType.PARAM_ERROR, "003", "10034", "参数冲突"),
    /**
     * 存在重复参数<br/>
     * C05004
     */
    REPEAT_PARAM(AbbreviatedErrorType.PARAM_ERROR, "004", "10035", "存在重复参数"),
    /**
     * 参数数量错误<br/>
     * C05005
     */
    PARAM_COUNT_ERROR(AbbreviatedErrorType.PARAM_ERROR, "005", "10036", "参数数量错误"),
    /**
     * 参数长度错误<br/>
     * C05006
     */
    PARAM_LENGTH_ERROR(AbbreviatedErrorType.PARAM_ERROR, "006", "10037", "参数长度错误"),
    /**
     * 参数格式错误<br/>
     * C05007
     */
    PARAM_FORMAT_ERROR(AbbreviatedErrorType.PARAM_ERROR, "007", "10038", "参数格式错误"),

    /**
     * 请输入正确的限速范围
     */
    PARAM_ILLEGAL_LENGTH_ERROR(AbbreviatedErrorType.PARAM_ERROR, "008", "10039", "请输入正确的限速范围"),
    IMEI_EMPTY_ERROR(AbbreviatedErrorType.PARAM_ERROR, "009", "100670", "请输入IMEI"),
    IMEI_SIZE_ERROR(AbbreviatedErrorType.PARAM_ERROR, "010", "100671", "每次添加最多500台设备"),

    NAME_CAN_ONLY_BE_UP_TO_100_CHARACTERS_ERROR(AbbreviatedErrorType.PARAM_ERROR, "011", "30300", "名称最多只可输入100个字符"),
    MAXIMUM_NUMBER_CAN_ONLY_BE_10_DIGITS_ERROR(AbbreviatedErrorType.PARAM_ERROR, "012", "30301", "自编号最多只可输入10位数字"),
    NOTES_CAN_BE_ENTERED_UP_TO_200_CHARACTERS_ERROR(AbbreviatedErrorType.PARAM_ERROR, "013", "30302", "备注最多只可输入200个字符"),
    MOST_SELECT_SIX_SENSOR_INFORMATION(AbbreviatedErrorType.PARAM_ERROR, "014", "30303", "最多只能选择6个传感器"),


    // endregion

    // region AbbreviatedErrorType.DATA_ERROR(请求数据异常)
    /**
     * 请求数据不存在<br/>
     * C06001
     */
    DATA_NOT_EXISTS(AbbreviatedErrorType.DATA_ERROR, "001","10069", "请求数据不存在"),
    /**
     * 价格有误<br/>
     * C06002
     */
    PRICE_ERROR(AbbreviatedErrorType.DATA_ERROR, "002","10041", "价格有误"),
    /**
     * 商品未上架<br/>
     * C06003
     */
    PRODUCT_NOT_ON_SALE(AbbreviatedErrorType.DATA_ERROR, "003", "10042", "商品未上架"),
    /**
     * 用户已停用<br/>
     * C06004
     */
    USER_DISABLE(AbbreviatedErrorType.DATA_ERROR, "004", "10043", "用户已停用"),
    /**
     * 数据已存在<br/>
     * C06005
     */
    DATA_ALREADY_EXISTS(AbbreviatedErrorType.DATA_ERROR, "005", "10044", "数据已存在"),
    /** 选择的时间段内无视频或视频列表已过期,请重新获取 */
    VIDEO_LIST_ISNULL(AbbreviatedErrorType.DATA_ERROR, "006", "30082", "选择的时间段内无视频或视频列表已过期,请重新获取"),
    /**
     * 该MAC已存在
     */
    MAC_ALREADY_EXISTS(AbbreviatedErrorType.DATA_ERROR, "007", "30083", "MAC已存在"),
    // endregion

    // region AbbreviatedErrorType.UPLOAD_FILE_ERROR(上传文件异常)
    /**
     * 文件类型不支持<br/>
     * C07001
     */
    FILE_TYPE_NOT_SUPPORT(AbbreviatedErrorType.UPLOAD_FILE_ERROR, "001","10047", "文件类型不支持"),
    /**
     * 文件大小异常<br/>
     * C07002
     */
    FILE_SIZE_ERROR(AbbreviatedErrorType.UPLOAD_FILE_ERROR, "002","10048", "文件大小异常"),
    // endregion

    // region AbbreviatedErrorType.OPERATING_ERROR(操作异常)
    /**
     * 不满足操作条件<br/>
     * C08001
     */
    NOT_MEETING_OPERATING_CONDITIONS(AbbreviatedErrorType.OPERATING_ERROR, "001","10049", "不满足操作条件"),
    /**
     * 无操作权限<br/>
     * C08002
     */
    NO_OPERATING_PERMISSION(AbbreviatedErrorType.OPERATING_ERROR, "002","10055", "无操作权限"),
    /**
     * 不支持的操作<br/>
     * C08003
     */
    NOT_SUPPORT_OPERATING(AbbreviatedErrorType.OPERATING_ERROR, "003","10056", "不支持的操作"),
    /**
     * 余额不足<br/>
     * C08004
     */
    INSUFFICIENT_BALANCE(AbbreviatedErrorType.OPERATING_ERROR, "004","10058", "余额不足"),
    /**
     * 验证码错误<br/>
     * C08005
     */
    VERIFIED_CODE_ERROR(AbbreviatedErrorType.OPERATING_ERROR, "005", "10059", "验证码错误"),
    /**
     * 操作频繁<br/>
     * C08006
     */
    FREQUENT_OPERATIONS(AbbreviatedErrorType.OPERATING_ERROR, "006", "10060", "操作频繁"),
    /**
     * token错误<br/>
     * C08007
     */
    TOKEN_ERROR(AbbreviatedErrorType.OPERATING_ERROR, "007", "10061", "token错误"),
    /**
     * 登录失败<br/>
     * C08008
     */
    LOGIN_ERROR(AbbreviatedErrorType.OPERATING_ERROR, "008", "10062", "登录失败"),
    // endregion
    // endregion



    // region SourceErrorType.SERVICE(服务错误)
    // region AbbreviatedErrorType.BUSINESS_DATA_ERROR(业务数据异常)
    /**
     * 业务数据不一致<br/>
     * S01001
     */
    BUSINESS_DATA_INCONSISTENT(AbbreviatedErrorType.BUSINESS_DATA_ERROR, "001", "10064", "业务数据不一致"),
    /**
     * 业务数据缺失<br/>
     * S01002
     */
    BUSINESS_DATA_NOT_EXISTS(AbbreviatedErrorType.BUSINESS_DATA_ERROR, "002", "10066", "业务数据缺失"),
    // endregion
    // endregion



    // region SourceErrorType.THIRD_PARTY(第三方错误)
    // region AbbreviatedErrorType.SMS_SERVICE_ERROR(短信服务异常)
    /**
     * 短信服务网络错误<br/>
     * T09001
     */
    SMS_SERVICE_NETWORK_ERROR(AbbreviatedErrorType.SMS_SERVICE_ERROR, "001", "10067", "短信服务网络错误"),
    /**
     * 短信服务业务错误<br/>
     * T09002
     */
    SMS_SERVICE_BUSINESS_ERROR(AbbreviatedErrorType.SMS_SERVICE_ERROR, "002", "10068", "短信服务业务错误"),
    // endregion
    // endregion

    ;

    static {
        EnumSingletonMapChecker.check(DetailedErrorType.class, DetailedErrorType::getErrorCode);
    }

    /** 翻译编码 */
    private final String transCode;
    /** 错误描述 */
    private final String errorDesc;
    /** 错误码 */
    private final String errorCode;

    /**
     * 详尽错误类型构造
     *
     * @param abbreviatedErrorType 简略错误类型
     * @param detailedErrorCode 详尽错误编码
     * @param transCode 翻译编码
     * @param errorDesc 错误描述
     */
    DetailedErrorType(AbbreviatedErrorType abbreviatedErrorType, String detailedErrorCode, String transCode, String errorDesc) {
        if (StringUtils.isBlank(detailedErrorCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " detailedErrorCode is blank");
        }
        if (StringUtils.isBlank(transCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " transCode is blank");
        }
        if (Objects.equals(detailedErrorCode, ErrorType.UNKNOWN_DETAILED_ERROR_CODE)
                || !ErrorType.DETAILED_PATTERN.matcher(detailedErrorCode).matches()) {
            throw new IllegalArgumentException(this.getClass().getName() + " detailedErrorCode [" + detailedErrorCode + "] is invalid");
        }
        this.transCode = transCode;
        this.errorDesc = errorDesc;
        this.errorCode = abbreviatedErrorType.getPrefixErrorCode() + detailedErrorCode;
    }

    @Override
    public String getPrefixErrorCode() {
        throw new UnsupportedOperationException(this.getClass().getName() + " unsupported getPrefixErrorCode");
    }
}