package com.swd.ljdw.general.entity.openapi.dto;

import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class OpenApiPositionHistoryDto extends PositionHistoryReqDto {
    private String token;
}
