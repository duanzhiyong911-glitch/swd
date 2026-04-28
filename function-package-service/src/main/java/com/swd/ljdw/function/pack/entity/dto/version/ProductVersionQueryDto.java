package com.swd.ljdw.function.pack.entity.dto.version;

import lombok.Builder;
import lombok.Data;

/**
 * @author huangjd
 * @date 2024/7/26 14:33
 */
@Data
@Builder
public class ProductVersionQueryDto {
    private Long entId;
    private Integer onSale;
}
