package com.swd.ljdw.function.pack.entity.vo.payment;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xJh
 * @date 2025/9/5
 * 批量续费结果
 **/
@Data
@NoArgsConstructor
public class CarBatchRenewVO {

    //imei号
    private String imei;

    //平台到期时间
    private String serviceTime;

}
