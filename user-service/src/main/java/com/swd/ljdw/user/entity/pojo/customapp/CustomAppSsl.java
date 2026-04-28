package com.swd.ljdw.user.entity.pojo.customapp;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * SSL证书配置表
 * @TableName t_custom_app_ssl
 */
@TableName(value ="t_custom_app_ssl")
@Data
public class CustomAppSsl implements Serializable {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用ID
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * SSL证书OSS路径
     */
    @TableField(value = "ssl_certificate_path")
    private String sslCertificatePath;

    /**
     * SSL证书文件名
     */
    @TableField(value = "ssl_cert_file_name")
    private String sslCertFileName;

    /**
     * 私钥文件OSS路径
     */
    @TableField(value = "private_key_path")
    private String privateKeyPath;

    /**
     * 私钥文件名
     */
    @TableField(value = "private_key_file_name")
    private String privateKeyFileName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}