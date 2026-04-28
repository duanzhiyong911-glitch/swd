package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName ClientImeiImportRecordDTO
 * @Author wuyz
 * @Date 2023/2/21 17:30
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientImeiImportRecordDTO extends CommonBaseReq {

    @ApiModelProperty(value = "套餐名称")
    private String packName;

    @ApiModelProperty(value = "批次号")
    private String batchNum;

    @ApiModelProperty(value = "操作账号")
    private String operateAccount;

    @ApiModelProperty(value = "服务商id（不传查全部，传查指定数据）")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    @ApiModelProperty(value = "目标用户id", hidden = true)
    private String targetUserId;

}
