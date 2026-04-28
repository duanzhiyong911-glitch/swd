package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/11
 */
@Data
public class RemoteSaasOrderDetailResDto {
    private Long orderId;

    private String busTradeNo;

    private Long carBatchId;

    private List<RemoteSaasOrderDetailCarBatchResDto> carBatchList;
}
