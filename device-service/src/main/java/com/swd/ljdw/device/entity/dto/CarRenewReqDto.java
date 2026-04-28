package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.device.entity.dto.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 续费记录请求参数
 *
 * @author saiuna
 * @Date: 2020/11/12  11:25
 */
@Data
@NoArgsConstructor
public class CarRenewReqDto extends BaseReq {

    /**
     * 卡类型（1：普通导入点；2：终身导入点；3：年卡；4：终身卡）
     */
    @ApiModelProperty(value = "卡类型（1：普通导入点；2：终身导入点；3：年卡；4：终身卡）")
    private Integer cardType;

    /**
     * 车辆编号（终端用户id）
     */
    @ApiModelProperty(value = "车辆编号（终端用户id）")
    private Long carId;

    /***
     * 消息中心详情号
     */
    @ApiModelProperty(value = "消息中心详情号")
    private String detailId;
}
