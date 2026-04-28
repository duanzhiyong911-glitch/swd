package com.swd.ljdw.function.pack.entity.pojo.pay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @ClassName VirtualOrderDTO
 * @Author wuyz
 * @Date 2023/4/19 19:42
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VirtualOrderDTO {

    private List<String> busTradeNos;

    private Map<String, Long> imeiAndOrderId;

    private List<String> imeis;

    private Long packId;

}
