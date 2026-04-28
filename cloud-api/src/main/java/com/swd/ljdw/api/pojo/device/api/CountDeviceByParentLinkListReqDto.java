package com.swd.ljdw.api.pojo.device.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2025/6/6
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountDeviceByParentLinkListReqDto {
    private List<String> parentLinkList;
    private Boolean subFlag;
}
