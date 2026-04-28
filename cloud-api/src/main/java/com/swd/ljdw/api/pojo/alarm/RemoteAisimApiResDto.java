package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/12
 */
@Data
public class RemoteAisimApiResDto {
    private Long employeeId;

    private Long entId;

    private String appId;

    private String apiKey;
}
