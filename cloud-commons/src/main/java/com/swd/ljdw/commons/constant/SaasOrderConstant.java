package com.swd.ljdw.commons.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
public class SaasOrderConstant {
    
    public static final Integer DEFAULT_ORDER_DELAY = 900;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    @Getter
    @AllArgsConstructor
    public enum OperateType {
        DEFAULT(0, "默认值", "DEFAULT",0),
        DEVICE_IMPORT(1, "设备导入", "LS",  505),
        VERSION_RENEW(2, "版本续订", "RC",  506),
        VERSION_RENEW_INCLUDE_SIM_CARD_RENEW(3, "版本续订（含SIM卡续费）", "RS",  507),
        VERSION_UPGRADE(4, "版本升级", "UG",  508),
        SIM_CARD_RENEW(5, "SIM卡续费", "RM",  509),
        ;
        /** 操作类型 */
        private final Integer operateType;
        /** 描述 */
        private final String description;
        /** 订单编号前缀 */
        private final String orderRef;
        /** 翻译码 */
        private final Integer transCode;

        private static final Map<Integer, String> TYPE_DESC_MAP;
        private static final Map<Integer, String> TYPE_REF_MAP;
        public static final Map<Integer, Integer> TYPE_TRANS_MAP;
        public static final List<Integer> TRANS_CODE_LIST;

        static {
            TYPE_DESC_MAP = Arrays.stream(values()).collect(Collectors.toMap(OperateType::getOperateType, OperateType::getDescription));
            TYPE_REF_MAP = Arrays.stream(values()).collect(Collectors.toMap(OperateType::getOperateType, OperateType::getOrderRef));
            TYPE_TRANS_MAP = Arrays.stream(values()).collect(Collectors.toMap(OperateType::getOperateType, OperateType::getTransCode));
            TRANS_CODE_LIST = Arrays.stream(values()).map(OperateType::getTransCode).collect(Collectors.toList());
        }

        public static String getDescByType(Integer operateType) {
            return TYPE_DESC_MAP.get(operateType);
        }

        public static String getRefByType(Integer operateType) {
            return TYPE_REF_MAP.get(operateType);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum OrderStatus {
        FINISHED(1, "已完成",510),
        WAITING(2, "待支付",511),
        /** 等同C端-已取消 */
        CANCELED(3, "已关闭",512),
        /** 已支付未发货 */
        PAID_NOT_SHIPPED(4, "已支付",513),
        ;
        /** 订单状态 */
        private final Integer orderStatus;
        /** 描述 */
        private final String description;
        /** 翻译码 */
        private final Integer transCode;

        public static final List<Integer> TRANS_CODE_LIST;
        public static final Map<Integer, Integer> TYPE_TRANS_MAP;
        static {
            TRANS_CODE_LIST = Arrays.stream(values()).map(OrderStatus::getTransCode).collect(Collectors.toList());
            TYPE_TRANS_MAP = Arrays.stream(values()).collect(Collectors.toMap(OrderStatus::getOrderStatus, OrderStatus::getTransCode));
        }

        public static String getDescByOrderStatus(Integer orderStatus) {
            for (OrderStatus value : OrderStatus.values()) {
                if (Objects.equals(orderStatus, value.getOrderStatus())) {
                    return value.getDescription();
                }
            }
            return null;
        }
    }


}
