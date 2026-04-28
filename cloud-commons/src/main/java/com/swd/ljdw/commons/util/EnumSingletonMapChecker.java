package com.swd.ljdw.commons.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 枚举唯一映射校验器
 *
 * @author LSY
 * @since 2024/8/12
 */
@Slf4j
public class EnumSingletonMapChecker {
    /**
     * 校验枚举的唯一映射
     *
     * @param targetEnum 校验的枚举类型对应的Class对象
     * @param keyMapper 唯一映射key的获取方法
     * @param <K> 唯一映射key的类型
     * @param <E> 校验的枚举类型
     *
     * @throws NullPointerException 当<code>targetEnum</code>或<code>keyMapper</code>为<code>null</code>时抛出
     * @throws IllegalArgumentException 当唯一映射key对应的枚举值不只一个时抛出
     */
    public static <K, E extends Enum<E>> void check(Class<E> targetEnum, Function<E, K> keyMapper) {
        Objects.requireNonNull(targetEnum);
        Objects.requireNonNull(keyMapper);

        E[] enumConstants = targetEnum.getEnumConstants();
        Map<K, List<E>> map = new HashMap<>(enumConstants.length);
        for (E enumConstant : enumConstants) {
            K key = keyMapper.apply(enumConstant);
            map.computeIfAbsent(key, k -> new ArrayList<>()).add(enumConstant);
        }

        List<Map.Entry<K, List<E>>> collect = map.entrySet().stream()
                .filter(e -> e.getValue().size() > 1)
                .peek(e -> log.error("{} has more than one mapping: {}", e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(collect)) {
            throw new IllegalArgumentException(targetEnum.getName() + " mapping error");
        }
    }
}
