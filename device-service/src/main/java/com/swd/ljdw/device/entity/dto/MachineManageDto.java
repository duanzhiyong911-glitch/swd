package com.swd.ljdw.device.entity.dto;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 设备管理入参
 * @Author ZCone
 * @Since 2022/5/13 13:55
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MachineManageDto extends BaseReq {

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "图片地址")
    private String imageUrl;

    @ApiModelProperty(value = "协议")
    private String agreement;

    @ApiModelProperty(value = "服务器")
    private String server;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "序列号")
    private Integer sort;

    @ApiModelProperty(value = "创建时间")
    private String createTime;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;


    public void checkParam(){

        if(CharSequenceUtil.isBlank(this.getMachineName())){
            throw new IllegalStateException("设备名称不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getImageUrl())){
            throw new IllegalStateException("图片地址不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getAgreement())){
            throw new IllegalStateException("协议不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getServer())){
            throw new IllegalStateException("服务器不能为空");
        }

    }
}
