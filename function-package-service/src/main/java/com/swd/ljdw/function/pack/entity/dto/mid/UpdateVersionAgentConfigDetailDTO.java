package com.swd.ljdw.function.pack.entity.dto.mid;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/5/28
 */
@Data
public class UpdateVersionAgentConfigDetailDTO {
    private Long detailId;
    private Long entId;
    private Long versionId;
    private Long periodId;
    private BigDecimal agentPrice;
}
