package com.swd.ljdw.protocol.common.channelHandler.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 基于标识位解码器
 *
 * @author LSY
 * @since 2021/11/12
 */
public class SymbolBasedFrameDecoder extends ByteToMessageDecoder {

    /** 开始标识数组 */
    private final ByteBuf[] startSymbols;
    /** 结束标识数组 */
    private final ByteBuf[] endSymbols;
    /** 最小帧长度 */
    private final int minFrameLength;
    /** TODO: 最大帧长度 */
    private final int maxFrameLength;
    /** 截除标识 */
    private final boolean stripDelimiter;
    /** TODO: 快速失败 */
    private final boolean failFast;
    /** 是否按下标对应标志符 */
    private final boolean matchByIndex;

    private int ignoreFrameLength;
    private int frameLength;

    public SymbolBasedFrameDecoder(ByteBuf[] startSymbols, ByteBuf[] endSymbols, int minFrameLength, int maxFrameLength, boolean stripDelimiter, boolean failFast, boolean matchByIndex) {
        this.startSymbols = startSymbols;
        this.endSymbols = endSymbols;
        this.minFrameLength = minFrameLength;
        this.maxFrameLength = maxFrameLength;
        this.stripDelimiter = stripDelimiter;
        this.failFast = failFast;
        this.matchByIndex = matchByIndex;
        reset();
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        if (in.readableBytes() < minFrameLength) {
            return;
        }
        try {
            Object decoded = decode(in);
            if (Objects.nonNull(decoded)) {
                out.add(decoded);
            }
        } finally {
            reset();
        }
    }

    private Object decode(ByteBuf in) {
        ByteBuf frame;
        for (int startSymbolIndex = 0; startSymbolIndex < startSymbols.length;){
            int firstMatchStartSymbolIndex = getFirstMatchStartSymbolIndex(in, startSymbols, startSymbolIndex);
            if (firstMatchStartSymbolIndex == -1) {
                return null;
            }
            ByteBuf[] matchEndSymbols = getEndSymbols(firstMatchStartSymbolIndex);
            int firstMatchEndSymbolIndex = getFirstMatchEndSymbolIndex(in, ignoreFrameLength + in.readerIndex(), matchEndSymbols);
            if (firstMatchEndSymbolIndex != -1) {
                if (stripDelimiter) {
                    int endSymbolLength = endSymbols[firstMatchEndSymbolIndex].readableBytes();
                    in.skipBytes(ignoreFrameLength);
                    frame = in.readRetainedSlice(frameLength - ignoreFrameLength - endSymbolLength);
                    in.skipBytes(endSymbolLength);
                } else {
                    int startSymbolLength = startSymbols[firstMatchStartSymbolIndex].readableBytes();
                    in.skipBytes(ignoreFrameLength - startSymbolLength);
                    frame = in.readRetainedSlice(frameLength - ignoreFrameLength + startSymbolLength);
                }
                return frame;
            } else if (matchByIndex) {
                startSymbolIndex = ++firstMatchStartSymbolIndex;
                reset();
            } else {
                return null;
            }
        }
        return null;
    }

    /**
     * 获取第一个匹配的标志符下标
     * @param in 入站数据
     * @param symbols 标识符数组
     * @param fromSymbolIndex 标识符数组开始下标
     * @return  第一个匹配的标志符下标
     */
    private int getFirstMatchStartSymbolIndex(ByteBuf in, ByteBuf[] symbols, int fromSymbolIndex) {
        return getFirstMatchSymbolIndex(in, in.readerIndex(), symbols, fromSymbolIndex , true);
    }

    /**
     * 获取第一个匹配的标志符下标
     * @param in 入站数据
     * @param symbols 标识符数组
     * @return  第一个匹配的标志符下标
     */
    private int getFirstMatchEndSymbolIndex(ByteBuf in, int fromInIndex, ByteBuf[] symbols) {
        return getFirstMatchSymbolIndex(in, fromInIndex, symbols, 0, false);
    }

    /**
     * 获取第一个匹配的标志符下标
     * @param in 入站数据
     * @param symbols 标识符数组
     * @param fromSymbolIndex 标识符数组开始下标
     * @param isStartSymbol 是否为开始标识符
     * @return  第一个匹配的标志符下标
     */
    private int getFirstMatchSymbolIndex(ByteBuf in, int fromInIndex, ByteBuf[] symbols, int fromSymbolIndex, boolean isStartSymbol) {
        int firstMatchSymbolIndex = -1;
        for (int index = fromSymbolIndex; index < symbols.length; index++) {
            if (checkMoreMatchIndex(in, fromInIndex, symbols[index], isStartSymbol)) {
                firstMatchSymbolIndex = index;
            }
        }
        return firstMatchSymbolIndex;
    }

    /**
     * 是否为更匹配指定标识符
     * @param in 入站消息
     * @param symbol 标识符
     * @param isStartSymbol 是否为开始标识符
     * @return 是否更匹配
     */
    private boolean checkMoreMatchIndex(ByteBuf in, int fromInIndex, ByteBuf symbol, boolean isStartSymbol) {
        int readerIndex = in.readerIndex();
        int writerIndex = in.writerIndex();
        for (int inIndex = fromInIndex; inIndex <= writerIndex - symbol.readableBytes(); inIndex++) {
            int inIndexMarker = inIndex;
            for (int symbolIndex = symbol.readerIndex(); symbolIndex < symbol.writerIndex(); symbolIndex++,inIndexMarker++) {
                if (in.getByte(inIndexMarker) != symbol.getByte(symbolIndex)) {
                    break;
                }
            }
            if (inIndexMarker - inIndex == symbol.readableBytes()) {
                int length = inIndexMarker - readerIndex;
                if (isStartSymbol && length < ignoreFrameLength) {
                    this.ignoreFrameLength = length;
                    return true;
                } else if (!isStartSymbol && length < frameLength) {
                    this.frameLength = length;
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取与开始结束符对应的结束标志符数组
     * @param startSymbolIndex 开始结束符下标
     * @return 结束标志符数组
     */
    private ByteBuf[] getEndSymbols(int startSymbolIndex) {
        return matchByIndex ? new ByteBuf[]{endSymbols[startSymbolIndex]} : endSymbols;
    }

    /**
     * 重置解码器
     */
    private void reset() {
        this.ignoreFrameLength = Integer.MAX_VALUE;
        this.frameLength = Integer.MAX_VALUE;
    }

    public static class Builder {

        private ByteBuf[] startSymbols;
        private ByteBuf[] endSymbols;
        private Integer minFrameLength;
        private Integer maxFrameLength;
        private boolean stripDelimiter;
        private boolean failFast;
        private boolean matchByIndex;
        private boolean needSort;

        /** ByteBuf可读长度倒序比较器 */
        private static final Comparator<ByteBuf> LENGTH_COMPARATOR = Comparator.comparingInt(ByteBuf::readableBytes).reversed();

        public Builder setStartSymbol(ByteBuf startSymbol) {
            this.startSymbols = new ByteBuf[]{startSymbol};
            return this;
        }

        public Builder setEndSymbol(ByteBuf endSymbol) {
            this.endSymbols = new ByteBuf[]{endSymbol};
            return this;
        }

        public Builder setStartSymbols(ByteBuf[] startSymbols) {
            this.startSymbols = startSymbols;
            return this;
        }

        public Builder setEndSymbols(ByteBuf[] endSymbols) {
            this.endSymbols = endSymbols;
            return this;
        }

        public Builder setMinFrameLength(Integer minFrameLength) {
            this.minFrameLength = minFrameLength;
            return this;
        }

        public Builder setMaxFrameLength(Integer maxFrameLength) {
            this.maxFrameLength = maxFrameLength;
            return this;
        }

        public Builder setStripDelimiter(boolean stripDelimiter) {
            this.stripDelimiter = stripDelimiter;
            return this;
        }

        public Builder setFailFast(boolean failFast) {
            this.failFast = failFast;
            return this;
        }

        public Builder setMatchByIndex(boolean matchByIndex) {
            this.matchByIndex = matchByIndex;
            return this;
        }

        public Builder setNeedSort(boolean needSort) {
            this.needSort = needSort;
            return this;
        }

        public SymbolBasedFrameDecoder build(){
            Assert.notEmpty(startSymbols);
            Assert.notEmpty(endSymbols);

            ByteBuf[] startSorted = sortSymbols(startSymbols);
            ByteBuf[] endSorted = sortSymbols(endSymbols);
            if (Objects.isNull(minFrameLength)) {
                minFrameLength = startSorted[startSorted.length - 1].readableBytes() + endSorted[endSorted.length - 1].readableBytes();
            }
            if (Objects.isNull(maxFrameLength)) {
                maxFrameLength = Integer.MAX_VALUE;
            }
            if (needSort) {
                startSymbols = startSorted;
                endSymbols = endSorted;
            }

            return new SymbolBasedFrameDecoder(startSymbols, endSymbols, minFrameLength, maxFrameLength, stripDelimiter, failFast, matchByIndex);
        }

        /**
         * 对标识符排序
         * @param symbols 标识符数组
         * @return 排序后的标识符数组
         */
        private ByteBuf[] sortSymbols(ByteBuf[] symbols) {
            Arrays.sort(symbols, LENGTH_COMPARATOR);
            return symbols;
        }
    }
}
