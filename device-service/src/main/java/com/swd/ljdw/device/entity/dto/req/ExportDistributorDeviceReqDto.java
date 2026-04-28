package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Data
@ApiModel("导出经销商设备列表请求实体")
public class ExportDistributorDeviceReqDto {
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("查询类型 1-设备名称 2-imei 3-车牌号 4-SimNo")
    private Integer queryType;
    @ApiModelProperty("查询字符串")
    private List<String> queryStrList;
    @ApiModelProperty("时间类型 1-导入时间 2-激活时间 3-到期时间")
    private Integer timeType;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty("设备类型")
    private Integer machineTypeId;
    @ApiModelProperty("状态 1：在线 2：离线 3：未用 4：到期，不传代表不按状态过滤")
    private Integer state;
    @ApiModelProperty("排序字段 1-激活时间 2-到期时间")
    private Integer orderBy;
    @ApiModelProperty("是否顺序")
    private Boolean asc;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("1：基本版的设备数量 2：标准版设备数量 3:标准版已过期设备数量")
    private Integer versionStatus;
    @ApiModelProperty("是否包含下级, 1:包含 0:不包含 不传默认包含")
    private Integer subFlag;
    @ApiModelProperty("导出列")
    private List<String> fieldNames;
    @ApiModelProperty("节点id, 经销商/政企/服务商/普通用户:组织ID ，个人")
    private Long id;
    @ApiModelProperty("carId")
    private Long carId;
    @ApiModelProperty(value = "版本类型 1：标准版 2：基础版 3:专业版 4:视频版")
    private Integer packVersion;
    @ApiModelProperty(value = "设备类型，1：视频设备，0：非视频设备，null：都查询")
    private Integer deviceType;
    @ApiModelProperty("到期时间:已过期（1）、7天内到期（2）、30天内到期（3）、全部（4）。默认显示：已过期；")
    private Integer expirTimeType;
    @ApiModelProperty(value = "到期类型:全部(1)、用户到期(2)、平台到期(3)。默认显示：全部")
    private Integer expirType;
    @ApiModelProperty(value = "分组ID")
    private Long groupId;
}
