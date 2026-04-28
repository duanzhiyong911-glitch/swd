package com.swd.ljdw.location.constant.consumer;

public enum MultimediaEnum {
    MULTIMEDIA_DECODE_00(0, "jpg"),
    MULTIMEDIA_DECODE_01(1, "tif"),
    MULTIMEDIA_DECODE_02(2, "mp3"),
    MULTIMEDIA_DECODE_03(3, "wav"),
    MULTIMEDIA_DECODE_04(4, "wmv")
    ;

    private int multimediaType;
    private String name;

    MultimediaEnum(int multimediaType, String name) {
        this.multimediaType = multimediaType;
        this.name = name;
    }

    public int getMultimediaType() {
        return multimediaType;
    }

    public void setMultimediaType(int multimediaType) {
        this.multimediaType = multimediaType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static String getByMultimediaType(Integer multimediaType) {
        for (MultimediaEnum multimediaEnum : MultimediaEnum.values()) {

            if (multimediaEnum.multimediaType == multimediaType) {
                return multimediaEnum.name;
            }
        }
        return null;
    }
}
