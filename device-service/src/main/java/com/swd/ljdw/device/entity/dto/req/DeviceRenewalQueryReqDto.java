package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author lrk
 * @date 2025/10/25
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeviceRenewalQueryReqDto extends PageDto {

    @ApiModelProperty("是否包含下级")
    private Boolean subFlag;

    @ApiModelProperty("设备名称或IMEI")
    private String deviceNameOrImei;

    @ApiModelProperty("设备Id")
    private Long carId;

    @NotNull
    @ApiModelProperty("企业ID")
    private Long entId;

    @ApiModelProperty("到期类型，1：全部；2：用户过期，3：平台过期")
    private Integer expireType;

    @ApiModelProperty("到期时间，1：已过期；2：7天内到期；3:30天内到期；4：全部；5：已过期+30天内过期")
    private Integer expireTimeType;

    @ApiModelProperty("是否正序")
    private Boolean asc;

    @ApiModelProperty("排序字段，2：平台到期；5：用户到期")
    private Integer orderBy;

    @ApiModelProperty("是否查询待续费，true：查询待续费；false：查询到期不续")
    private Boolean toRenewal;

}
