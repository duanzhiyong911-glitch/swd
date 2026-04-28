package com.swd.ljdw.api.pojo.device.api;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description OpenApiCarGroupDto
 * @Author wangyi
 * @Date 2025-02-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OpenApiCarGroupDto extends CarGroupDto {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
}
