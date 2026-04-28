package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 超多条件搜索
 * @author saiuna
 * @Date: 2021/3/24  15:35
 */
@Data
@ToString
public class CarStatusResp {
    @ApiModelProperty("全部：0，运动：1，静止：2，超速：3，怠速：4，离线：5，到期：6，未激活：7")
    private Integer statusType;
    @ApiModelProperty("数量")
    private AtomicInteger carCount = new AtomicInteger(0);
    public void addCount(Integer add){
        if (Objects.isNull(add) || add == 1){
            carCount.incrementAndGet();
        } else {
            carCount.addAndGet(add);
        }
    }
}
