package com.swd.ljdw.user.entity.dto.customapp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 20438
 */
@Data
@ApiModel("定制应用SSL配置DTO")
public class CustomAppSslDTO {

    @ApiModelProperty(value = "SSL证书OSS路径")
    private String sslCertificatePath;

    @ApiModelProperty(value = "SSL证书文件名")
    private String sslCertFileName;

    @ApiModelProperty(value = "私钥文件OSS路径")
    private String privateKeyPath;

    @ApiModelProperty(value = "私钥文件名")
    private String privateKeyFileName;
}