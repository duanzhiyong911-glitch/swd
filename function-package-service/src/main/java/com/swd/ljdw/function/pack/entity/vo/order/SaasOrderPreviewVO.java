package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@ApiModel("订单预览入参")
public class SaasOrderPreviewVO {

    @ApiModelProperty("预览合计金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAmount;
    @ApiModelProperty("预览车辆信息列表")
    private List<SaasOrderPreviewCarVO> previewCarList;

}
