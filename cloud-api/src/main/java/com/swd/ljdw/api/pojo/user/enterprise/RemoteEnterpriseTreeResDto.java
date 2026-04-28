package com.swd.ljdw.api.pojo.user.enterprise;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description RemoteEnterpriseTreeResDto
 * @Author wangyi
 * @Date 2024-12-01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteEnterpriseTreeResDto {
    @ApiModelProperty("企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("层级")
    private Integer entLevel;
    @ApiModelProperty("直属设备数量")
    private Integer deviceCount;
    @ApiModelProperty("所有设备数量（包含下级）")
    private Integer allDeviceCount;
    @ApiModelProperty("父链路")
    private String parentLink;
    
    @ApiModelProperty("直属下级（经销商）数量")
    private Integer subDistributorCount;
    @ApiModelProperty("直属下级（服务商）数量")
    private Integer subServiceProviderCount;
    @ApiModelProperty("直属下级（政企）数量")
    private Integer subGovernmentEnterpriseCount;
    @ApiModelProperty("直属下级总数")
    private Integer subCount;
}
