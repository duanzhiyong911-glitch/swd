package com.swd.ljdw.location.constant.consumer;

public enum AmrDecodeEnum {
    AMR_DECODE_04(0x04, 13),
    AMR_DECODE_0C(0x0C, 14),
    AMR_DECODE_14(0x14, 16),
    AMR_DECODE_1C(0x1C, 18),
    AMR_DECODE_24(0x24, 20),
    AMR_DECODE_2C(0x2C, 21),
    AMR_DECODE_34(0x34, 27),
    AMR_DECODE_3C(0x3C, 32),
    ;

    private int header;
    private int length;

    AmrDecodeEnum(int header, int length) {
        this.header = header;
        this.length = length;
    }

    public int getHeader() {
        return header;
    }

    public void setHeader(int header) {
        this.header = header;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public static AmrDecodeEnum getByHeader(Integer header) {
        for (AmrDecodeEnum amrDecodeEnum : AmrDecodeEnum.values()) {

            if (amrDecodeEnum.header == header) {
                return amrDecodeEnum;
            }
        }
        return null;
    }
}
