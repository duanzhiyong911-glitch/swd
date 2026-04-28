package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.util.EnumSingletonMapChecker;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 简略错误类型(一级错误类型)<br/>
 * <b>不建议直接使用，仅无法确认细分二级错误类型{@link DetailedErrorType}时使用</b><br/>
 * <br/>
 * 简略错误编码(构造函数中的abbreviatedErrorCode)要求：<br/>
 * <ul>
 *     <li>2个数字</li>
 *     <li>各简略错误编码具有唯一性</li>
 * </ul>
 *
 * @author LSY
 * @since 2024/8/12
 */
@Getter
public enum AbbreviatedErrorType implements ErrorType {
    // region SourceErrorType.CLIENT(客户端错误)
    /**
     * 请求异常<br/>
     * C01000
     */
    REQUEST_ERROR(SourceErrorType.CLIENT, "01", "10006", "请求异常"),
    /**
     * 菜单权限异常 <br/>
     * C02000
     */
    MENU_PERMISSIONS_ERROR(SourceErrorType.CLIENT, "02", "10007", "菜单权限异常"),
    /**
     * 功能权限异常 <br/>
     * C03000
     */
    FUNCTION_PERMISSIONS_ERROR(SourceErrorType.CLIENT, "03", "10008", "功能权限异常"),
    /**
     * 数据权限异常 <br/>
     * C04000
     */
    DATA_PERMISSIONS_ERROR(SourceErrorType.CLIENT, "04", "10009", "数据权限异常"),
    /**
     * 参数异常(参数格式/取值校验) <br/>
     * C05000
     */
    PARAM_ERROR(SourceErrorType.CLIENT, "05", "10010", "参数异常"),
    /**
     * 请求数据异常(依据参数获取的数据异常，例如指定的设备不存在，版本未上架) <br/>
     * C06000
     */
    DATA_ERROR(SourceErrorType.CLIENT, "06", "10011", "请求数据异常"),
    /**
     * 上传文件异常 <br/>
     * C07000
     */
    UPLOAD_FILE_ERROR(SourceErrorType.CLIENT, "07", "10012", "上传文件异常"),
    /**
     * 操作异常 <br/>
     * C08000
     */
    OPERATING_ERROR(SourceErrorType.CLIENT, "08", "10013", "操作异常"),
    // endregion

    // region SourceErrorType.SERVICE(服务错误)
    /**
     * 业务数据异常(后端查询出的数据存在不一致等) <br/>
     * S01000
     */
    BUSINESS_DATA_ERROR(SourceErrorType.SERVICE, "01", "10014", "业务数据异常"),
    /**
     * 超时异常<br/>
     * S02000
     */
    TIMEOUT_ERROR(SourceErrorType.SERVICE, "02", "10015", "超时异常"),
    /**
     * 容灾触发<br/>
     * S03000
     */
    DISASTER_RECOVERY_ERROR(SourceErrorType.SERVICE, "03", "10016", "容灾触发"),
    /**
     * 系统资源异常<br/>
     * S04000
     */
    SYSTEM_RESOURCE_ERROR(SourceErrorType.SERVICE, "04", "10017", "系统资源异常"),
    // endregion

    // region SourceErrorType.THIRD_PARTY(第三方错误)
    /**
     * 负载均衡异常<br/>
     * T01000
     */
    LOAD_BALANCING_ERROR(SourceErrorType.THIRD_PARTY, "01", "10018", "负载均衡异常"),
    /**
     * 数据库异常<br/>
     * T02000
     */
    DATABASE_ERROR(SourceErrorType.THIRD_PARTY, "02", "10019", "数据库异常"),
    /**
     * 缓存异常<br/>
     * T03000
     */
    CACHE_ERROR(SourceErrorType.THIRD_PARTY, "03", "10020", "缓存异常"),
    /**
     * 消息队列异常<br/>
     * T04000
     */
    MSG_QUEUE_ERROR(SourceErrorType.THIRD_PARTY, "04", "10021", "消息队列异常"),
    /**
     * 配置中心异常<br/>
     * T05000
     */
    CONFIG_CENTER_ERROR(SourceErrorType.THIRD_PARTY, "05", "10022", "配置中心异常"),
    /**
     * 服务注册发现中心异常<br/>
     * T06000
     */
    SERVICE_REGISTRATION_DISCOVERY_ERROR(SourceErrorType.THIRD_PARTY, "06", "10023", "服务注册发现中心异常"),
    /**
     * 对象存储异常<br/>
     * T07000
     */
    OSS_ERROR(SourceErrorType.THIRD_PARTY, "07", "10024", "对象存储异常"),
    /**
     * 邮件服务异常<br/>
     * T08000
     */
    EMAIL_SERVICE_ERROR(SourceErrorType.THIRD_PARTY, "08", "10025", "邮件服务异常"),
    /**
     * 短信服务异常<br/>
     * T09000
     */
    SMS_SERVICE_ERROR(SourceErrorType.THIRD_PARTY, "09", "10026", "短信服务异常"),
    /**
     * 函数计算异常<br/>
     * T10000
     */
    FUNCTION_CALCULATION_ERROR(SourceErrorType.THIRD_PARTY, "10", "10027", "函数计算异常"),
    // endregion
    ;

    static {
        EnumSingletonMapChecker.check(AbbreviatedErrorType.class, AbbreviatedErrorType::getErrorCode);
    }

    /** 错误码前缀 */
    private final String prefixErrorCode;
    /** 翻译编码 */
    private final String transCode;
    /** 错误描述 */
    private final String errorDesc;
    /** 错误码 */
    private final String errorCode;

    /**
     * 错误来源错误类型构造
     *
     * @param sourceErrorType 错误来源错误类型
     * @param abbreviatedErrorCode 简略错误编码
     * @param transCode 翻译编码
     * @param errorDesc 错误描述
     */
    AbbreviatedErrorType(SourceErrorType sourceErrorType, String abbreviatedErrorCode, String transCode, String errorDesc) {
        if (StringUtils.isBlank(abbreviatedErrorCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " abbreviatedErrorCode is blank");
        }
        if (StringUtils.isBlank(transCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " transCode is blank");
        }
        if (Objects.equals(abbreviatedErrorCode, ErrorType.UNKNOWN_ABBREVIATED_ERROR_CODE)
                || !ErrorType.ABBREVIATED_PATTERN.matcher(abbreviatedErrorCode).matches()) {
            throw new IllegalArgumentException(this.getClass().getName() + " abbreviatedErrorCode [" + abbreviatedErrorCode + "] is invalid");
        }
        this.prefixErrorCode = sourceErrorType.getPrefixErrorCode() + abbreviatedErrorCode;
        this.transCode = transCode;
        this.errorDesc = errorDesc;
        this.errorCode = this.prefixErrorCode + UNKNOWN_DETAILED_ERROR_CODE;
    }
}
