package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ClientImeiImportRecordVo
 * @Author wuyz
 * @Date 2023/2/21 17:38
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientImeiImportRecordVo {

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("批次号")
    private Long batchNum;

    @ApiModelProperty("设备总数")
    private Integer deviceNums;

    @ApiModelProperty("目标用户id（即服务商的B端用户id）")
    private String targetUserId;

    @ApiModelProperty("服务商名称")
    private String serviceProviderName;

    @ApiModelProperty("服务商的登录账号")
    private String serviceProviderAccount;

    @ApiModelProperty("套餐id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty("套餐类型：1.基础服务类")
    private String packType;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("操作用户")
    private String operateUser;

    @ApiModelProperty("操作账号")
    private String operateAccount;

    @ApiModelProperty("操作用户id")
    private String operateUserId;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;
}