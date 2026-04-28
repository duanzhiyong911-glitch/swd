package com.swd.ljdw.device.constant;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.device.entity.dto.LimitValue;
import com.swd.ljdw.device.entity.dto.OrderParameterResDto;
import com.swd.ljdw.device.entity.dto.Range;
import com.swd.ljdw.device.entity.dto.UnitConstraint;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/11/13
 */
@Slf4j
@Getter
public enum RuleType {
    /** 数量范围 */
    COUNT_RANGE("countRange") {
        @Override
        public void setRule(String ruleStr, OrderParameterResDto orderParameterVo) {
            Range range = getRange(ruleStr);
            if (Objects.nonNull(range)) {
                orderParameterVo.setCountStartRange(Integer.valueOf(range.getStart()));
                orderParameterVo.setCountEndRange(Integer.valueOf(range.getEnd()));
            }
        }

        @Override
        public void checkRule(String ruleStr, Object value) {
            if (!(value instanceof List)) {
                thr(ruleStr, value);
            }
            Range range = getRange(ruleStr);
            int size = ((List<Object>) value).size();
            int start = Integer.parseInt(range.getStart());
            int end = Integer.parseInt(range.getEnd());
            if (size < start || size > end) {
                thr(ruleStr, value);
            }
        }

        private Range getRange(String ruleStr) {
            return Optional.ofNullable(ruleStr)
                    .map(info -> JSON.parseObject(info, Range.class))
                    .orElse(null);
        }
    },
    /** 限定值 */
    LIMIT_VALUE("limitValue") {
        @Override
        public void setRule(String ruleStr, OrderParameterResDto orderParameterVo) {
            List<LimitValue> limitValueList = getLimitValues(ruleStr);
            if (CollectionUtils.isEmpty(limitValueList)) {
                return;
            }
            for (LimitValue limitValue : limitValueList) {
                limitValue.setDisplayName(limitValue.getDisplayName());
            }
            orderParameterVo.setLimitValueList(limitValueList);
        }

        @Override
        public void checkRule(String ruleStr, Object value) {
            List<String> valueList = getLimitValues(ruleStr)
                    .stream()
                    .map(LimitValue::getValue)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(valueList)) {
                return;
            }
            if (value instanceof List) {
                ((List<Object>) value).stream()
                        .map(Objects::toString)
                        .forEach(ele -> {
                            if (!checkSingle(ele, valueList)) {
                                thr(ruleStr, value);
                            }
                        });
            } else if (!checkSingle(Objects.toString(value), valueList)) {
                thr(ruleStr, value);
            }
        }

        private boolean checkSingle(String ele, List<String> valueList) {
            return valueList.contains(ele);
        }

        private List<LimitValue> getLimitValues(String ruleStr) {
            return Optional.ofNullable(ruleStr)
                    .map(info -> JSON.parseArray(info, LimitValue.class))
                    .orElse(Collections.emptyList());
        }
    },
    /** 带单位的限制 */
    UNIT_CONSTRAINT("unitConstraint") {
        @Override
        public void setRule(String ruleStr, OrderParameterResDto orderParameterVo) {
            List<UnitConstraint> unitConstraintList = getUnitConstraints(ruleStr);
            if (CollectionUtils.isEmpty(unitConstraintList)) {
                return;
            }
            for (UnitConstraint unitConstraint : unitConstraintList) {
                unitConstraint.setDisplayName(unitConstraint.getDisplayName());
            }
            orderParameterVo.setUnitConstraintList(unitConstraintList);
        }

        @Override
        public void checkRule(String ruleStr, Object value) {
            BigDecimal val;
            if (value instanceof Number) {
                val = NumberUtil.toBigDecimal((Number) value);
            } else if (value instanceof String) {
                val = new BigDecimal((String) value);
            } else {
                thr(ruleStr, value);
                return;
            }
            List<UnitConstraint> unitConstraintList = getUnitConstraints(ruleStr);
            if (CollectionUtils.isEmpty(unitConstraintList)) {
                return;
            }

            Range range = getRange(unitConstraintList);
            if (Objects.isNull(range)) {
                return;
            }
            BigDecimal start = NumberUtil.toBigDecimal(range.getStart());
            BigDecimal end = NumberUtil.toBigDecimal(range.getEnd());
            if (val.compareTo(start) < 0 || val.compareTo(end) > 0) {
                thr(ruleStr, value);
            }
        }

        private Range getRange(List<UnitConstraint> unitConstraintList) {
            UnitConstraint sendUnit = null;
            BigDecimal sendMulti = null;
            for (UnitConstraint unitConstraint : unitConstraintList) {
                if (Objects.isNull(sendUnit)) {
                    sendUnit = unitConstraint;
                    sendMulti = new BigDecimal(sendUnit.getMultiple());
                    continue;
                }
                BigDecimal multi = new BigDecimal(unitConstraint.getMultiple());
                if (multi.compareTo(sendMulti) < 0) {
                    sendUnit = unitConstraint;
                    sendMulti = multi;
                }
            }

            return Objects.isNull(sendUnit) ? null : sendUnit.getValueRange();
        }

        private List<UnitConstraint> getUnitConstraints(String ruleStr) {
            return Optional.ofNullable(ruleStr)
                    .map(info -> JSON.parseArray(info, UnitConstraint.class))
                    .orElse(Collections.emptyList());
        }
    },
    /** 取值范围 */
    VALUE_RANGE("valueRange") {
        @Override
        public void setRule(String ruleStr, OrderParameterResDto orderParameterVo) {
            Range range = getRange(ruleStr);
            if (Objects.nonNull(range)) {
                orderParameterVo.setValueStartRange(range.getStart());
                orderParameterVo.setValueEndRange(range.getEnd());
            }
        }

        @Override
        public void checkRule(String ruleStr, Object value) {
            BigDecimal val;
            if (value instanceof Number) {
                val = NumberUtil.toBigDecimal((Number) value);
            } else if (value instanceof String) {
                val = new BigDecimal((String) value);
            } else {
                thr(ruleStr, value);
                return;
            }
            Range range = getRange(ruleStr);
            BigDecimal start = NumberUtil.toBigDecimal(range.getStart());
            BigDecimal end = NumberUtil.toBigDecimal(range.getEnd());
            if (val.compareTo(start) < 0 || val.compareTo(end) > 0) {
                thr(ruleStr, value);
            }
        }

        private Range getRange(String ruleStr) {
            return Optional.ofNullable(ruleStr)
                    .map(info -> JSON.parseObject(info, Range.class))
                    .orElse(null);
        }
    },
    REVERSED("reversed") {
        @Override
        public void setRule(String ruleStr, OrderParameterResDto orderParameterVo) {
            boolean reversed = BooleanUtil.toBoolean(ruleStr);
            orderParameterVo.setReversed(reversed);
        }

        @Override
        public void checkRule(String ruleStr, Object value) {
            // do nothing
        }
    };

    private final String key;

    RuleType(String key) {
        this.key = key;
    }

    public abstract void setRule(String ruleStr, OrderParameterResDto orderParameterVo);

    public abstract void checkRule(String ruleStr, Object value);

    private static void thr(String ruleStr, Object value) {
        log.error("下发指令参数校验错误, 校验规则: {}, 值: {}", ruleStr, JSON.toJSONString(value));
        throw new IllegalArgumentException("参数不合法");
    }

    public static void setAllRule(String rule, OrderParameterResDto orderParameterResDto) {
        Map<String, String> ruleMap = JSON.parseObject(rule, new TypeReference<Map<String, String>>() {});
        for (RuleType ruleType : values()) {
            String ruleStr = ruleMap.get(ruleType.getKey());
            if (StringUtils.isNotBlank(ruleStr)) {
                ruleType.setRule(ruleStr, orderParameterResDto);
            }
        }
    }

    public static void checkAllRule(String rule, Object value) {
        Map<String, String> ruleMap = JSON.parseObject(rule, new TypeReference<Map<String, String>>() {});
        for (RuleType ruleType : values()) {
            String ruleStr = ruleMap.get(ruleType.getKey());
            if (StringUtils.isNotBlank(ruleStr)) {
                ruleType.checkRule(ruleStr, value);
            }
        }
    }
}
