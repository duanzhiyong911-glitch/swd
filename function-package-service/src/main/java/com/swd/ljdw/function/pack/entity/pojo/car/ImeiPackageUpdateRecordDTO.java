package com.swd.ljdw.function.pack.entity.pojo.car;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @ClassName ImeiPackageUpdateRecordDTO
 * @Author wuyz
 * @Date 2023/2/21 10:59
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImeiPackageUpdateRecordDTO extends CommonBaseReq {

    @ApiModelProperty(value = "套餐内容")
    private String packName;

    @ApiModelProperty(value = "设备号")
    private String imei;

    @ApiModelProperty(value = "批次号")
    private Long batchNum;

    @ApiModelProperty(value = "批次号列表(imei搜索条件使用)", hidden = true)
    private List<Long> batchNumList;

    @ApiModelProperty(value = "操作账号")
    private String operateAccount;

    @ApiModelProperty(value = "关联订单号（充值单号）")
    private String busTradeNo;

}
