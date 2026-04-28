package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CarWorkTimerDto implements Serializable {

    /**
     * 设备唯一标识
     */
    @Size(max= 15,message="编码长度不能超过15")
    @ApiModelProperty("设备唯一标识")
    @Length(max= 15,message="编码长度不能超过15")
    private String imei;

    /**
     * 批量设备标识
     */
    @ApiModelProperty("批量设备标识")
    private List<String> imeis;

    /**
     * 是否开启（0.关闭  1.开启）
     */
    @NotNull(message="[是否开启（0.关闭  1.开启）]不能为空")
    @ApiModelProperty("是否开启（0.关闭  1.开启）")
    private Integer status ;

    /**
     * 执行类型（1.每天  2.固定日期）
     */
    @NotNull(message="[执行类型（1.每天  2.固定日期）]不能为空")
    @ApiModelProperty("执行类型（1.每天  2.固定日期）")
    private Integer controlType;

    /**
     * 工作类型（0.无工作  1.断油电）
     */
    @NotNull(message="[工作类型（0.无工作  1.断油电）]不能为空")
    @ApiModelProperty("工作类型（0.无工作  1.断油电）")
    private List<String> workType;

    /**
     * 开始日期
     */
    @ApiModelProperty("开始日期")
    private String startDate;

    /**
     * 结束日期
     */
    @ApiModelProperty("结束日期")
    private String endDate;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private String endTime;
}
