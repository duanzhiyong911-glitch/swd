package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/**
 * 服务商订单生成Dto
 */
@Data
public class ProviderOrderCreateDTO extends OrderDTO {
    @ApiModelProperty("支付金额")
    private String amount;
    @ApiModelProperty("设备列表")
    private String deviceIdList;
    @ApiModelProperty("剩余次数")
    private Integer residueDegree;
    @ApiModelProperty("套餐id")
    private String packId;
    @ApiModelProperty("企业id（服务商id）")
    private Long entId;
    @ApiModelProperty("币种")
    private String currency = "CNY";

    //============以下字段为代码逻辑填充数据===========
    @ApiModelProperty(value = "套餐类型", hidden = true)
    private Integer packType;
    @ApiModelProperty(value = "套餐名称", hidden = true)
    private String packName;
    @ApiModelProperty(value = "设备数量", hidden = true)
    private Integer equipmentCount;
    @ApiModelProperty(value = "支付者名称", hidden = true)
    private String payUserName;
    @ApiModelProperty(value = "支付者账号", hidden = true)
    private String payUserAccount;
    @ApiModelProperty(value = "支付id", hidden = true)
    private Long payId;
    @ApiModelProperty(value = "设备id", hidden = true)
    private Set<Long> carIds;

    public Long getPackId() {
        return !CharSequenceUtil.isEmpty(packId) ? Long.valueOf(packId) : null;
    }

    public List<String> getDeviceIdLists() {
        List<String> deviceIdLists = null;
        if (!CharSequenceUtil.isEmpty(deviceIdList)) {
            String[] devices = deviceIdList.split(",|，");
            deviceIdLists = Arrays.stream(devices).collect(Collectors.toList());
        }
        return deviceIdLists;
    }

    public String getCarIds() {
        StringJoiner stringJoiner = new StringJoiner(",");
        carIds.forEach(carId -> stringJoiner.add(String.valueOf(carId)));
        return stringJoiner.toString();
    }
}
