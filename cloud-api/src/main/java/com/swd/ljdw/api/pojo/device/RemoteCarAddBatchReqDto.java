package com.swd.ljdw.api.pojo.device;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/17
 */
@Data
public class RemoteCarAddBatchReqDto {
    private Long batchId;
    private Integer funcPackType;
    private Long funcPackId;
    private String funcPackName;
    private String serviceTime;
    private Integer lifetime;

    private String busTradeNo;
}
