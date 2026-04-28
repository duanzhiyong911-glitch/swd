package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.util.BitOperator;

/**
 * 异或校验处理器
 *
 * @author LSY
 * @since 2022/8/16
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class BCCCheckerHandler extends CheckerHandler {
    private static final int BCC_LENGTH = 1;
    private static final CheckFunction CHECK_FUNCTION = BitOperator::getChecksumXOR;

    public BCCCheckerHandler(Integer fieldStartIndex, Integer startIndex) {
        this(fieldStartIndex, startIndex,null);
    }

    public BCCCheckerHandler(Integer fieldStartIndex, Integer startIndex, Integer endIndex) {
        super(fieldStartIndex, BCC_LENGTH, startIndex, endIndex, CHECK_FUNCTION);
    }
}
