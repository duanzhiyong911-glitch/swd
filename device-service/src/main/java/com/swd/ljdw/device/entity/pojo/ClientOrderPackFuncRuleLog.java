package com.swd.ljdw.device.entity.pojo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
public class ClientOrderPackFuncRuleLog {

    /**
     *主键
     */
    private Long id;
    /**
     *套餐id
     */
    private Long packLogId;
    /**
     * 功能id
     */
    private Long funcId;
    /**
     *有效时长
     */
    private Integer validDuration;
    /**
     *生效规则;1.天 2.月 3.年
     */
    private Integer validDurationUnit;
    /**
     *按月计算;0.否 1.是
     */
    private Integer calculateByMonth;
    /**
     *功能参数;用来表示录音时长、可查询天数、定位间隔
     */
    private Integer param;
    /**
     *生效类型;1.当月生效 2.次月生效
     */
    private Integer validType;
    /**
     *成本价
     */
    private BigDecimal primePrice;
    /**
     *备注
     */
    private String remark;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *更新时间
     */
    private Date updateTime;
}
