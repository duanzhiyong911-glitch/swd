package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientImeiImportRecord
 * @Description C端导入记录
 * @Author wuyz
 * @Date 2023/2/21 16:17
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientImeiImportRecord {

    @ApiModelProperty("导入记录id")
    private Long id;

    @ApiModelProperty("批次号")
    private Long batchNum;

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("套餐id")
    private Long packId;

    @ApiModelProperty("套餐类型 (1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务 8.其他)")
    private Integer packType;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("目标用户id")
    private Long targetUserId;

    @ApiModelProperty("操作用户id")
    private Long operateUserId;

    @ApiModelProperty("操作用户")
    private String operateUser;

    @ApiModelProperty("操作账号")
    private String operateAccount;

    @ApiModelProperty("设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty("设备类型名称")
    private String machineTypeName;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
