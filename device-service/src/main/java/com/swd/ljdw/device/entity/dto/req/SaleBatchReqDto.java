package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author LSY
 * @since 2024/3/7
 */
@Data
@ApiModel("销售设备查询请求实体")
public class SaleBatchReqDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("imei列表")
    private Set<String> imeiList;
    @ApiModelProperty("用户到期时间")
    private String customExpireTime;
    @ApiModelProperty("销售记录备注")
    private String remark;
}
