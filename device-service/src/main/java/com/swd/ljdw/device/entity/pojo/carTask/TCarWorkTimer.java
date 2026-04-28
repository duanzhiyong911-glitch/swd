package com.swd.ljdw.device.entity.pojo.carTask;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
* 设备定时任务entity
* @TableName tcarworktimer
*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("tcarworktimer")
public class TCarWorkTimer implements Serializable {

    /**
    * 主键id
    */
    @NotNull(message="[主键id]不能为空")
    @ApiModelProperty("主键id")
    private Long id;

    /**
    * 设备唯一标识
    */
    @NotBlank(message="[设备唯一标识]不能为空")
    @Size(max= 15,message="编码长度不能超过15")
    @ApiModelProperty("设备唯一标识")
    @Length(max= 15,message="编码长度不能超过15")
    private String imei;

    /**
    * 设备名称
    */
    @NotBlank(message="[设备名称]不能为空")
    @Size(max= 50,message="编码长度不能超过50")
    @ApiModelProperty("设备名称")
    @Length(max= 50,message="编码长度不能超过50")
    private String equipmentName;

    /**
    * 是否开启（0.关闭  1.开启）
    */
    @NotNull(message="[是否开启（0.关闭  1.开启）]不能为空")
    @ApiModelProperty("是否开启（0.关闭  1.开启）")
    private Integer status;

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
    private String workType;

    /**
    * 开始日期
    */
    @ApiModelProperty("开始日期")
//    @JSONField(format = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
    * 结束日期
    */
    @ApiModelProperty("结束日期")
//    @JSONField(format = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
    * 开始时间
    */
    @ApiModelProperty("开始时间")
//    @JSONField(format = "HH:mm:ss")
    private LocalTime startTime;

    /**
    * 结束时间
    */
    @ApiModelProperty("结束时间")
//    @JSONField(format = "HH:mm:ss")
    private LocalTime endTime;

    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
//    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
//    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
    * 创建人id
    */
    @ApiModelProperty("创建人id")
    private Long fkId;

    /**
     * 创建人id
     */
    @ApiModelProperty("1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户")
    private Integer fkIdType;

    /**
     * 目标状态,true为断油电,false为恢复油电
     */
    @ApiModelProperty("目标状态,true为断油电,false为恢复油电")
    private boolean targetStatus;

    private Long userId;

    public boolean getTargetStatus() {
        return targetStatus;
    }
}
