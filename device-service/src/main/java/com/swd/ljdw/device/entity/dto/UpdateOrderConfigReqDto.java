package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/24
 */
@Data
@ApiModel("单条指令编辑接口请求实体")
public class UpdateOrderConfigReqDto {
    @ApiModelProperty(value = "指令主键", required = true)
    private Long orderId;
    @ApiModelProperty("指令类型 0:查询指令 1:设置指令 2:更多指令 3:录音")
    private Integer orderType;
    @ApiModelProperty("指令组翻译编码, 删除指令组传空字符串")
    private String orderGroupTranscode;
    @ApiModelProperty("控制类型 0:查询指令 1:设置指令 2:控制指令 3:录音 4:自定义 5:远程抓拍")
    private Integer controlType;
    @ApiModelProperty("指令名称翻译")
    private String orderTransCode;
    @ApiModelProperty("指令白话文模板")
    private String orderTemplate;
    @ApiModelProperty("指令备注翻译编码")
    private String remarkTransCode;
    @ApiModelProperty("指令日志查询参数")
    private String orderLogKey;
    @ApiModelProperty("适配范围， PC,IOS,ANDROID")
    private List<String> displayList;
    @ApiModelProperty("所需权限，默认不传。接口会按指令类型生成")
    private String permission;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("提交确认")
    private Boolean supplyConfirmMsg;
    @ApiModelProperty("指令参数配置列表")
    private List<UpdateParameterConfigReqDto> parameterConfigList;
}
