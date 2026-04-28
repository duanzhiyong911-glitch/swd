package com.swd.ljdw.function.pack.entity.po;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author LSY
 * @since 2024/7/24
 */
@Data
public class VersionAgentPrice {
    private Long versionId;
    private BigDecimal agentPrice;
}
