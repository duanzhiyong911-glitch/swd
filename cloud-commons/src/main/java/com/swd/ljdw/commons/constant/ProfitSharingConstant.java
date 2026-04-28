package com.swd.ljdw.commons.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分账常数
 *
 * @author hugc
 * @date 2023/01/26
 */
public class ProfitSharingConstant {
    /**
     * 账号状态，0：可用
     */
    public static final int ACCOUNT_STATUS_ENABLE = 0;
    /**
     * 账号状态，1：不可用
     */
    public static final int ACCOUNT_STATUS_DISABLE = 1;



    /**
     * 账号类型，1：冻结
     */
    public static final int ACCOUNT_TYPE_FROZEN = 1;

    /**
     * 账号类型，2：可用
     */
    public static final int ACCOUNT_TYPE_ENABLE = 2;

    /**
     * 收入类型，0：收入
     */
    public static final int ACCOUNT_INOUT_TYPE_IN = 0;
    /**
     * 收入类型，1：支出
     */
    public static final int ACCOUNT_INOUT_TYPE_OUT = 1;

    /**
     * 交易类型，0：分账
     */
    public static final int TRADE_TYPE_PROFIT = 0;

    /**
     * 交易类型，1：提现
     */
    public static final int TRADE_TYPE_WITHDRAW = 1;


    /**
     * 配置类型，0：平台
     */
    public static final int TYPE_PLATFORM = 0;

    /**
     * 配置类型，1：服务商
     */
    public static final int TYPE_SERVICE = 1;

    /**
     * 分账配置更新类型，修改
     */
    public static final int PROFIT_SHARING_CONFIG_CHANGE_TYPE_UPDATE = 0;

    /**
     * 分账配置更新类型，客户转移
     */
    public static final int PROFIT_SHARING_CONFIG_CHANGE_TYPE_TRANSFER = 1;

    /**
     * 分账配置更新类型，删除
     */
    public static final int PROFIT_SHARING_CONFIG_CHANGE_TYPE_DELETE = 2;

    /**
     * 币种，CNY：人民币
     */
    public static final String CURRENCY_TYPE_CNY = "CNY";

    /**
     * 币种，USD：美元
     */
    public static final String CURRENCY_TYPE_USD = "USD";

    /**
     * 语言,中文:cn
     */
    public static final String LANG_CN = "zh_CN";

    /**
     *  分账默认平台配置，用户id：1
     */
    public static final Long CONFIG_DEFAULT_BIS_USER_ID = 1L;
    /**
     *  分账默认平台配置，服务商id：1
     */
    public static final Long CONFIG_DEFAULT_SERVICE_PROVIDER_ID = 1L;
    /**
     * 分账默认平台配置，服务商名称：swd
     */
    public static final String CONFIG_DEFAULT_SERVICE_PROVIDER_NAME = "swd";
    /**
     *  分账默认平台配置，分账链路id：1
     */
    public static final Long CONFIG_DEFAULT_BELONG_SERVICE_ID = 1L;
    /**
     *  分账默认平台配置，配置id：1
     */
    public static final Long CONFIG_DEFAULT_ID = 1L;
    /**
     * 服务商等级：1 - 一级服务商
     */
    public static final Integer Tier_1_Service_Provider = 1;
    /**
     * 服务商等级：2 - 二级服务商
     */
    public static final Integer Tier_2_Service_Provider = 2;
    /**
     * 服务商等级：3 - 三级服务商
     */
    public static final Integer Tier_3_Service_Provider = 3;
    /**
     * 服务商状态：0 - 可用
     */
    public static final Integer SERVICE_PROVIDER_STATUS_ENABLE = 0;
    /**
     * 服务商状态：1 - 停用
     */
    public static final Integer SERVICE_PROVIDER_STATUS_STOP = 1;
    /**
     * 服务商状态：2 - 删除
     */
    public static final Integer SERVICE_PROVIDER_STATUS_REMOVED = 2;

    /**
     * 分账详单状态:0 冻结
     */
    public static final Integer PROFIT_SHARING_DETAIL_STATUS_FREEZE = 0;
    /**
     * 分账详单状态:1 已到账
     */
    public static final Integer PROFIT_SHARING_DETAIL_STATUS_SUCCESS = 1;
    /**
     * 分账详单状态:2 解冻失败
     */
    public static final Integer PROFIT_SHARING_DETAIL_STATUS_FAIL = 2;

    /**
     * 金额类型：1.收支金额 2.冻结金额 3.已到账金额
     */
    public static final Integer AMOUNT_TYPE_OUTIN = 1;
    public static final Integer AMOUNT_TYPE_FREEZE = 2;
    public static final Integer AMOUNT_TYPE_RECEIVED = 3;

    @Getter
    @AllArgsConstructor
    public enum ProfitStatus {
        FROZEN(0, "冻结中"),
        UNFROZEN(1, "已解冻"),
        FROZEN_FAIL(2, "解冻失败"),
        ;
        /** 状态 */
        private final Integer status;
        /** 状态描述 */
        private final String description;

        private static final Map<Integer, String> PROFIT_STATUS_MAP;

        static {
            PROFIT_STATUS_MAP = Arrays.stream(ProfitStatus.values()).collect(Collectors.toMap(ProfitStatus::getStatus, ProfitStatus::getDescription));
        }

        public static String getDescByStatus(Integer status) {
            return PROFIT_STATUS_MAP.get(status);
        }
    }

}
