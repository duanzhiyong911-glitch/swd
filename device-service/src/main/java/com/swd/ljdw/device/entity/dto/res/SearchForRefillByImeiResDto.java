package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author LSY
 * @since 2024/3/14
 */
@Data
@ApiModel("续订版本设备查询响应实体")
public class SearchForRefillByImeiResDto {
    @ApiModelProperty("允许分配设备列表")
    private List<SearchCarDto> carList;
    @ApiModelProperty("终身版本设备列表")
    private List<String> lifetimeVersionList;
    @ApiModelProperty("不存在的设备列表")
    private List<String> notExistsList;
    @ApiModelProperty("版本不一致设备列表")
    private List<String> notSameVersionList;

    @Data
    @ApiModel("允许续订设备")
    public static class SearchCarDto {
        @ApiModelProperty("imei")
        private String imei;
        @ApiModelProperty("设备名称")
        private String machineName;
        @ApiModelProperty("iccid")
        private String iccid;
        @ApiModelProperty("平台服务费")
        private BigDecimal serviceFee;
        @ApiModelProperty("SIM卡费用")
        private BigDecimal cardFee;
    }
}
