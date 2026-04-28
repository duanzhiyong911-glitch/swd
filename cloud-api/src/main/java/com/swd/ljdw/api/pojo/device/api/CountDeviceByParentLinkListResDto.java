package com.swd.ljdw.api.pojo.device.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2025/6/6
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountDeviceByParentLinkListResDto {
    private String parentLink;
    private Integer deviceCount;
}
