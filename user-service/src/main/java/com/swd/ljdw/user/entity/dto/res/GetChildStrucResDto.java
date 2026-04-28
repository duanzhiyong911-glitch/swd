package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.commons.pojo.AbstractTree;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/4/19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "组织树层级响应实体", parent = AbstractTree.class)
public class GetChildStrucResDto extends AbstractTree<GetChildStrucResDto> {
    @ApiModelProperty("节点id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty("节点名称")
    private String name;
    @ApiModelProperty("管理账号")
    private String userName;
    @ApiModelProperty("父级id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    @ApiModelProperty("节点层级")
    private Integer level;
    @ApiModelProperty("直属设备数量")
    private Integer deviceCount;
    @ApiModelProperty("所有设备数量（包含下级）")
    private Integer allDeviceCount;
    @ApiModelProperty("直属视频设备数量")
    private Integer videoDeviceCount;
    @ApiModelProperty("所有视频设备数量（包含下级）")
    private Integer allVideoDeviceCount;

    @ApiModelProperty("用户到期设备数量")
    private Integer customExpireDeviceCount;
    @ApiModelProperty("用户到期7天到期设备数量")
    private Integer custom7DayExpireDeviceCount;
    @ApiModelProperty("用户到期30天到期设备数量")
    private Integer custom30DayExpireDeviceCount;
    @ApiModelProperty("平台到期设备数量")
    private Integer serviceExpireDeviceCount;
    @ApiModelProperty("平台到期7天到期设备数量")
    private Integer service7DayExpireDeviceCount;
    @ApiModelProperty("平台到期30天到期设备数量")
    private Integer service30DayExpireDeviceCount;
    @ApiModelProperty("所有已到期设备数量")
    private Integer allExpireDeviceCount;
    @ApiModelProperty("所有7天到期设备数量")
    private Integer all7DayExpireDeviceCount;
    @ApiModelProperty("所有30天到期设备数量")
    private Integer all30DayExpireDeviceCount;

    @ApiModelProperty("用户到期设备数量（包含下级）")
    private Integer customExpireDeviceCountSub;
    @ApiModelProperty("用户到期7天到期设备数量（包含下级）")
    private Integer custom7DayExpireDeviceCountSub;
    @ApiModelProperty("用户到期30天到期设备数量（包含下级）")
    private Integer custom30DayExpireDeviceCountSub;
    @ApiModelProperty("平台到期设备数量（包含下级）")
    private Integer serviceExpireDeviceCountSub;
    @ApiModelProperty("平台到期7天到期设备数量（包含下级）")
    private Integer service7DayExpireDeviceCountSub;
    @ApiModelProperty("平台到期30天到期设备数量（包含下级）")
    private Integer service30DayExpireDeviceCountSub;
    @ApiModelProperty("所有已到期设备数量（包含下级）")
    private Integer allExpireDeviceCountSub;
    @ApiModelProperty("所有7天到期设备数量（包含下级）")
    private Integer all7DayExpireDeviceCountSub;
    @ApiModelProperty("所有30天到期设备数量（包含下级）")
    private Integer all30DayExpireDeviceCountSub;

    @ApiModelProperty("状态, 0,可用  1,禁用")
    private Integer status;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("直属下级（经销商）数量")
    private Integer subDistributorCount;
    @ApiModelProperty("直属下级（服务商）数量")
    private Integer subServiceProviderCount;
    @ApiModelProperty("直属下级（政企）数量")
    private Integer subGovernmentEnterpriseCount;
    @ApiModelProperty("直属下级总数")
    private Integer subCount;
    @ApiModelProperty("是否有下级")
    private Boolean hasChild;
}
