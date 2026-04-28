package com.swd.ljdw.multimedia.enums;


public enum TR11FileTypeEnum {
    WAV(4, "wav"),

    OGG(5, "ogg"),

    MP3(6, "mp3"),

    AMR(7, "amr");

    private Integer type;
    private String suffix;

    TR11FileTypeEnum(Integer type, String suffix) {
        this.type = type;
        this.suffix = suffix;
    }

    public Integer getType() {
        return type;
    }

    public String getSuffix() {
        return suffix;
    }

    public static String getFileFormat(Integer fileType) {
        for (TR11FileTypeEnum fileTypeEnum : TR11FileTypeEnum.values()) {
            if (fileTypeEnum.type == fileType) {
                return fileTypeEnum.getSuffix();
            }
        }
        return null;
    }
}
