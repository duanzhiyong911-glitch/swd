package com.swd.ljdw.api.pojo.multimedia;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class RemoteVoiceUploadDto implements Serializable {

    private  byte[] fileData;
    private  String bucketName;
    private  String fileName;

    public RemoteVoiceUploadDto() {
    }

    public RemoteVoiceUploadDto(byte[] fileData, String bucketName, String fileName) {
        this.fileData = fileData;
        this.bucketName = bucketName;
        this.fileName = fileName;
    }
}
