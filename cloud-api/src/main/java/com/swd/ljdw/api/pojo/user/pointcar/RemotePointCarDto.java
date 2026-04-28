package com.swd.ljdw.api.pojo.user.pointcar;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemotePointCarDto {

    /**
     * 消耗点卡
     */
    private Integer reduceNum;
    /**
     * 是否终身：1.是 0.否
     */
    private Integer lifetime;
    /**
     * 操作类型;操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费
     */
    private Integer operateType;

    /**
     * 扣除所属组织
     */
    private Long entId;

    private Long operaEmployeeId;

    private String busTradeNo;

    /**
     * 是否付费
     */
    private boolean pay;


}
