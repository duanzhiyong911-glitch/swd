package com.swd.ljdw.gateway.entity;

import lombok.Getter;

/**
 * @author LSY
 * @since 2025/9/28
 */
@Getter
public class LimitResult {
    private final boolean limited;
    private final long remain;

    private static final LimitResult ALLOWED = new LimitResult(false, 0);

    private LimitResult(boolean limited, long remain) {
        this.limited = limited;
        this.remain = remain;
    }

    public static LimitResult allowed() {
        return ALLOWED;
    }

    public static LimitResult banned(long remain) {
        return new LimitResult(true, remain);
    }
}
