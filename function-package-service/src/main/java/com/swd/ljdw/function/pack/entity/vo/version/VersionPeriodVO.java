package com.swd.ljdw.function.pack.entity.vo.version;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本周期返参")
public class VersionPeriodVO {

    @ApiModelProperty(value = "周期id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long periodId;

    @ApiModelProperty(value = "版本id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionId;

    @ApiModelProperty(value = "指导价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal guidingPrice;

    @ApiModelProperty(value = "成本价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal primePrice;

    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;

    @ApiModelProperty(value = "版本开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "版本结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

}