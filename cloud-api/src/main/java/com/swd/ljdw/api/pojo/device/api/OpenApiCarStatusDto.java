package com.swd.ljdw.api.pojo.device.api;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description OpenApiCarStatusDto
 * @Author wangyi
 * @Date 2025-02-20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OpenApiCarStatusDto extends CarStatusDto {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
}
