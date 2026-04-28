package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * @author LSY
 * @since 2022/11/10
 */
public class AttachDataMsg {
    private String fileName;
    private Long offset;
    private Long length;
    @JSONField(serialize = false)
    private byte[] data;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getOffset() {
        return offset;
    }

    public void setOffset(Long offset) {
        this.offset = offset;
    }

    public Long getLength() {
        return length;
    }

    public void setLength(Long length) {
        this.length = length;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
