package com.swd.ljdw.general.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;

/**
 * @description: 定制app推送配置信息
 * @author: yanliang
 * @create: 2025-06-10 15:20
 **/

@Data
@Accessors(chain = true)
@ApiModel("定制app推送配置信息")
public class AppPushConfigDto {


    @ApiModelProperty("定制方 应用app名称")
    @NotBlank(message = "应用app名称不能为空")
    private String appName;

    @ApiModelProperty("连接类型 与前端clientType一致,否则就是默认配置defaultName")
    @NotBlank(message = "连接类型不能为空")
    private String clientType;

    @ApiModelProperty("app推送手机类型 0 IOS，1安卓，2华为，3小米，4荣耀，5OPPEO，6vivo")
    @NotBlank(message = "app推送手机类型不能为空")
    private Integer pushType;

    @ApiModelProperty("team id")
    private String teamId;

    @ApiModelProperty("key id")
    private String keyId;

    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("app推送主题 对应IOS BundleId Ios必填项")
    private String topic;

    @NotBlank(message = "私钥文件不能为空")
    private MultipartFile file;
}
