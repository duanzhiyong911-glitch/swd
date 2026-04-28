package com.swd.ljdw.function.pack.entity.dto.version;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本周期入参")
public class VersionPeriodSaveDTO {

    @ApiModelProperty(value = "指导价")
    private BigDecimal guidingPrice;

    @ApiModelProperty(value = "成本价")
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
