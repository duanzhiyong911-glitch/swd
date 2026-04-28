package com.swd.ljdw.general.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @description: 定制app推送配置信息
 * @author: yanliang
 * @create: 2025-06-10 15:32
 **/
@Data
@Accessors(chain = true)
public class AppPushConfig {

    @ApiModelProperty("定制方 应用app名称")
    private String appName;

    @ApiModelProperty("连接类型 与前端clientType一致")
    private String clientType;

    @ApiModelProperty("app推送手机类型 0 IOS，1安卓，2华为，3小米，4荣耀，5OPPEO，6vivo")
    private Integer pushType;

    @ApiModelProperty("team id")
    private String teamId;

    @ApiModelProperty("key id")
    private String keyId;

    @ApiModelProperty("私钥文件oss 访问地址")
    private String cerPath;

    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("推送主题 对应IOS BundleId")
    private String topic;

    @ApiModelProperty("更新时间 UTC")
    private Date updateTime;

    @ApiModelProperty("创建时间 UTC")
    private Date createTime;
}
