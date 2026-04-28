package com.swd.ljdw.api.pojo.general;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 *
 * @author: saiuna
 * @Date: 2020/9/9  9:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SysLogReqDto extends TimeRangePageDto {
    @ApiModelProperty(value = "业务类型")
    private String moduleTitle;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "客户编号")
    private Long entId;

    @ApiModelProperty(value = "结果")
    private Boolean success;

    @ApiModelProperty(value = "操作类型, " +
            "新增:insert,修改:update,保存:save," +
            "删除:delete,授权:grant,导出:export," +
            "导入:import,查询:select,转移:trans," +
            "销售:sale,续费:renew,控制:control," +
            "其它:other,登录:login,升级:upgrade," +
            "支付:pay,取消:cancel,关联:association," +
            "回复:reply,设置:set,重置:reset," +
            "反馈:feedback,")
    private String actionName;

    @ApiModelProperty("是否包含下级")
    private Boolean subUser;

    @ApiModelProperty(hidden = true)
    private Long fkId;

    @ApiModelProperty(hidden = true)
    private Integer fkIdType;
}
