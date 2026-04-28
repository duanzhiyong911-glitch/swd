package com.swd.ljdw.api.pojo.user.profit;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "AccountChangeRecordsDTO", description = "账户变更记录DTO")
public class RemoteAccountChangeRecordsDTO extends CommonBaseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "服务商ID", required = true)
    private String serviceProviderId;

    @ApiModelProperty(value = "类型")
    private Integer type;

    @ApiModelProperty(value = "记录单号（账户表主键id）")
    private Long recordId;

}
