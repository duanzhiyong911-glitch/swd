package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/12/11
 */
@Data
public class RemoteSaasOrderDetailCarBatchResDto {
    private Long carId;

    private String imei;

    private String machineName;

    private BigDecimal amount;

    private String iccid;

    private BigDecimal iccidRenewAmount;
}
