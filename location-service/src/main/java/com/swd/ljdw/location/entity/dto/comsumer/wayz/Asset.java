package com.swd.ljdw.location.entity.dto.comsumer.wayz;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Asset {
    /**
     * 设备 ID，使用用户自定义的值，如 UUID；需要保证同一
     * 设备 id 不变，不同设备 id 不能重复
     */
    private String id;
}
