package com.swd.ljdw.protocol.support;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * B/C端平台标识上下文
 *
 * @author LSY
 * @since 2024/12/18
 * @see com.swd.ljdw.protocol.constant.PlatformFlag
 */
public class PlatformFlagContext {
    private static final ThreadLocal<Integer> PLATFORM_FLAG = new ThreadLocal<>();

    public static boolean exists() {
        return Optional.of(PLATFORM_FLAG)
                .map(ThreadLocal::get)
                .isPresent();
    }

    public static Integer get() {
        return Optional.of(PLATFORM_FLAG)
                .map(ThreadLocal::get)
                .orElseThrow(() -> new NoSuchElementException("B/C端平台标识缺失"));
    }

    public static void set(Integer platformFlag) {
        PLATFORM_FLAG.set(platformFlag);
    }

    public static void reset() {
        PLATFORM_FLAG.remove();
    }
}
