package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ImeiPackageUpdateRecordVo
 * @Author wuyz
 * @Date 2023/2/21 14:29
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImeiPackageUpdateRecordVo {

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("批次号")
    private Long batchNum;

    @ApiModelProperty("设备数量")
    private Integer equipmentCount;

    @ApiModelProperty("套餐类型：2.免费赠送类")
    private String packType;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("操作用户")
    private String operateUser;

    @ApiModelProperty("操作账号")
    private String operateAccount;

    @ApiModelProperty("关联订单号")
    private Long giveOrderId;

    @ApiModelProperty("关联订单号(充值单号)")
    private String busTradeNo;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;
}
