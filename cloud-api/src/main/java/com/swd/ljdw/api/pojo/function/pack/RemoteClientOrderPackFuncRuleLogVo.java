package com.swd.ljdw.api.pojo.function.pack;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteClientOrderPackFuncRuleLogVo {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "套餐日志id")
    private Long orderPackLogId;

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    @ApiModelProperty(value = "有效时长")
    private Integer validDuration;

    @ApiModelProperty(value = "生效规则;1.天 2.月 3.年")
    private Integer validDurationUnit;

    @ApiModelProperty(value = "按月计算;0.否 1.是")
    private Integer calculateByMonth;

    @ApiModelProperty(value = "功能参数;用来表示录音时长、可查询天数、定位间隔")
    private Integer param;

    @ApiModelProperty(value = "生效类型;1.当月生效 2.次月生效")
    private Integer validType;

    @ApiModelProperty(value = "成本价")
    private BigDecimal primePrice;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}
